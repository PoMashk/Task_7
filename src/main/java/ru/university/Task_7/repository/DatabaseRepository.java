package ru.university.Task_7.repository;

import ru.university.Task_7.model.*;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

public class DatabaseRepository implements CollectionRepository {
    private final DataSource dataSource;

    public DatabaseRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void initializeDatabase() {
        try (InputStream input = DatabaseRepository.class.getResourceAsStream("/schema.sql")) {
            if (input == null) throw new IllegalStateException("Не найден schema.sql");
            String sql = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection connection = dataSource.getConnection()) {
                connection.setAutoCommit(false);
                try (Statement statement = connection.createStatement()) {
                    for (String query : sql.split(";")) {
                        if (!query.isBlank()) statement.executeUpdate(query);
                    }
                    connection.commit();
                } catch (SQLException e) {
                    connection.rollback();
                    throw e;
                }
            }
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Ошибка подготовки БД: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Disk> getDiscs() {
        String sql = "SELECT d.id, d.description, m.id AS type_id, m.name AS type_name "
                + "FROM disk d JOIN media_type m ON d.media_type_id = m.id ORDER BY d.id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Disk> disks = new ArrayList<>();
            while (result.next()) {
                UUID id = result.getObject("id", UUID.class);
                MediaType type = new MediaType(result.getObject("type_id", UUID.class),
                        result.getString("type_name"));
                disks.add(new Disk(id, type, getDiskCategories(connection, id),
                        result.getString("description")));
            }
            return disks;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка чтения дисков: " + e.getMessage(), e);
        }
    }

    private List<Category> getDiskCategories(Connection connection, UUID diskId) throws SQLException {
        String sql = "SELECT c.id, c.name FROM category c "
                + "JOIN disk_category dc ON c.id = dc.category_id WHERE dc.disk_id = ? ORDER BY c.id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, diskId);
            try (ResultSet result = statement.executeQuery()) {
                List<Category> categories = new ArrayList<>();
                while (result.next()) {
                    categories.add(new Category(result.getObject("id", UUID.class), result.getString("name")));
                }
                return categories;
            }
        }
    }

    @Override
    public void addDisk(Disk disk) {
        String sql = "INSERT INTO disk (id, media_type_id, description) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setObject(1, disk.getId());
                    statement.setObject(2, disk.getMediaType().getId());
                    statement.setString(3, disk.getDescription());
                    statement.executeUpdate();
                }
                addDiskCategories(connection, disk);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка добавления диска: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateDisk(Disk disk) {
        String sql = "UPDATE disk SET media_type_id = ?, description = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setObject(1, disk.getMediaType().getId());
                    statement.setString(2, disk.getDescription());
                    statement.setObject(3, disk.getId());
                    if (statement.executeUpdate() == 0) {
                        connection.rollback();
                        return false;
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM disk_category WHERE disk_id = ?")) {
                    statement.setObject(1, disk.getId());
                    statement.executeUpdate();
                }
                addDiskCategories(connection, disk);
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка обновления диска: " + e.getMessage(), e);
        }
    }

    private void addDiskCategories(Connection connection, Disk disk) throws SQLException {
        String sql = "INSERT INTO disk_category (disk_id, category_id) VALUES (?, ?) "
                + "ON CONFLICT (disk_id, category_id) DO NOTHING";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Category category : disk.getCategories()) {
                statement.setObject(1, disk.getId());
                statement.setObject(2, category.getId());
                statement.executeUpdate();
            }
        }
    }

    @Override
    public boolean deleteDisk(UUID id) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM disk WHERE id = ?")) {
            statement.setObject(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления диска: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MediaType> getMediaTypes() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT id, name FROM media_type ORDER BY id");
             ResultSet result = statement.executeQuery()) {
            List<MediaType> types = new ArrayList<>();
            while (result.next()) {
                types.add(new MediaType(result.getObject("id", UUID.class), result.getString("name")));
            }
            return types;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка чтения типов: " + e.getMessage(), e);
        }
    }

    @Override
    public void addMediaType(MediaType type) {
        insertDictionaryItem("INSERT INTO media_type (id, name) VALUES (?, ?)", type.getId(), type.getName());
    }

    @Override
    public List<Category> getCategories() {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT id, name FROM category ORDER BY id");
             ResultSet result = statement.executeQuery()) {
            List<Category> categories = new ArrayList<>();
            while (result.next()) {
                categories.add(new Category(result.getObject("id", UUID.class), result.getString("name")));
            }
            return categories;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка чтения категорий: " + e.getMessage(), e);
        }
    }

    @Override
    public void addCategory(Category category) {
        insertDictionaryItem("INSERT INTO category (id, name) VALUES (?, ?)", category.getId(), category.getName());
    }

    private void insertDictionaryItem(String sql, UUID id, String name) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, id);
            statement.setString(2, name);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка сохранения справочника: " + e.getMessage(), e);
        }
    }
}
