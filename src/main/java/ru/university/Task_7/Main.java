package ru.university.Task_7;

import org.postgresql.ds.PGSimpleDataSource;
import ru.university.Task_7.controller.ConsoleController;
import ru.university.Task_7.repository.DatabaseRepository;
import ru.university.Task_7.service.CollectionService;

import javax.sql.DataSource;

public class Main {
    public static void main(String[] args) {
        try {
            DataSource dataSource = createDataSource();
            DatabaseRepository repository = new DatabaseRepository(dataSource);
            repository.initializeDatabase();
            CollectionService service = new CollectionService(repository);
            ConsoleController controller = new ConsoleController(service);
            controller.start();
        } catch (RuntimeException e) {
            System.err.println("Не удалось запустить приложение: " + e.getMessage());
            System.err.println("Проверьте, что PostgreSQL запущена на localhost:5432 и создана база task7.");
            System.exit(1);
        }
    }

    public static DataSource createDataSource() {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setServerNames(new String[]{"localhost"});
        dataSource.setPortNumbers(new int[]{5432});
        dataSource.setDatabaseName("task7");
        dataSource.setUser("task7");
        dataSource.setPassword("task7");

        return dataSource;
    }
}
