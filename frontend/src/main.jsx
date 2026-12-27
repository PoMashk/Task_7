import React, { useEffect, useRef, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { request } from './api.js';
import './styles.css';

const emptyForm = { mediaTypeId: '', categoryIds: [], description: '' };

function App() {
  const [disks, setDisks] = useState([]);
  const [types, setTypes] = useState([]);
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editing, setEditing] = useState(null);
  const [query, setQuery] = useState('');
  const [pending, setPending] = useState(true);
  const [error, setError] = useState('');
  const [loaded, setLoaded] = useState(false);
  const [message, setMessage] = useState('');
  const descriptionField = useRef(null);

  async function run(action) {
    setPending(true);
    setError('');
    setMessage('');
    try {
      await action();
    } catch (failure) {
      setError(failure.message);
    } finally {
      setPending(false);
    }
  }

  async function loadCollection() {
    const [diskList, typeList, categoryList] = await Promise.all([
      request('/disks'),
      request('/media-types'),
      request('/categories'),
    ]);
    setDisks(diskList);
    setTypes(typeList);
    setCategories(categoryList);
    setLoaded(true);
  }

  useEffect(() => {
    run(loadCollection);
  }, []);

  function updateField(key, value) {
    setForm(current => ({ ...current, [key]: value }));
  }

  function toggleCategory(id, checked) {
    setForm(current => ({
      ...current,
      categoryIds: checked
        ? [...current.categoryIds, id]
        : current.categoryIds.filter(categoryId => categoryId !== id),
    }));
  }

  function resetForm() {
    setEditing(null);
    setForm(emptyForm);
  }

  function editDisk(disk) {
    setEditing(disk.id);
    setForm({
      description: disk.description,
      mediaTypeId: disk.mediaType.id,
      categoryIds: disk.categories.map(category => category.id),
    });
    descriptionField.current.focus();
  }

  function saveDisk(event) {
    event.preventDefault();
    run(async () => {
      const disk = editing
        ? await request('/disks/' + editing, 'PUT', form)
        : await request('/disks', 'POST', form);
      setDisks(current => editing
        ? current.map(item => item.id === disk.id ? disk : item)
        : [disk, ...current]);
      resetForm();
      setMessage(editing ? 'Изменения сохранены.' : 'Диск добавлен.');
    });
  }

  function deleteDisk(disk) {
    if (!window.confirm('Удалить диск «' + disk.description + '»?')) {
      return;
    }
    run(async () => {
      await request('/disks/' + disk.id, 'DELETE');
      setDisks(current => current.filter(item => item.id !== disk.id));
      if (editing === disk.id) {
        resetForm();
      }
      setMessage('Диск удалён.');
    });
  }

  function addDictionaryItem(event, path, setItems) {
    event.preventDefault();
    const dictionaryForm = event.currentTarget;
    const name = new FormData(dictionaryForm).get('name');
    run(async () => {
      await request(path, 'POST', { name });
      dictionaryForm.reset();
      setItems(await request(path));
      setMessage('Справочник обновлён.');
    });
  }

  const search = query.trim().toLowerCase();
  const visibleDisks = disks.filter(disk => disk.description.toLowerCase().includes(search));

  return (
    <>
      <header className="top">
        <div className="wrap">
          <h1>Коллекция дисков</h1>
          {loaded && <p className="total">Записей в коллекции: {disks.length}</p>}
        </div>
      </header>
      <main className="wrap">
        {error && <div className="notice error" role="alert">{error}</div>}
        {message && <div className="notice" role="status">{message}</div>}
        {!loaded && (
          pending ? <p role="status">Загружаем коллекцию…</p>
            : <button onClick={() => run(loadCollection)}>Повторить загрузку</button>
        )}
        {loaded && (
          <div className="layout">
            <section className="catalog" aria-labelledby="catalog-title">
              <h2 id="catalog-title">Диски</h2>
              <label htmlFor="search">Поиск по описанию</label>
              <input id="search" type="search" value={query} onChange={event => setQuery(event.target.value)} />
              {visibleDisks.length === 0 && (
                <p className="empty">{search ? 'Ничего не найдено.' : 'В коллекции пока нет дисков.'}</p>
              )}
              <ul className="disk-list">
                {visibleDisks.map(disk => (
                  <li className="disk" key={disk.id}>
                    <div className="disk-info">
                      <span className="format">{disk.mediaType.name}</span>
                      <h3>{disk.description}</h3>
                      {disk.categories.length > 0 && (
                        <p>{disk.categories.map(category => category.name).join(' · ')}</p>
                      )}
                    </div>
                    <div className="actions">
                      <button className="secondary" disabled={pending} onClick={() => editDisk(disk)}>Изменить</button>
                      <button className="secondary danger" disabled={pending} onClick={() => deleteDisk(disk)}>Удалить</button>
                    </div>
                  </li>
                ))}
              </ul>
            </section>
            <aside className="sidebar">
              <section className="panel" aria-labelledby="form-title">
                <h2 id="form-title">{editing ? 'Редактировать диск' : 'Добавить диск'}</h2>
                <form onSubmit={saveDisk} className="disk-form">
                  <label>
                    Описание
                    <textarea ref={descriptionField} required rows="3" value={form.description}
                      onChange={event => updateField('description', event.target.value)} />
                  </label>
                  <label>
                    Тип носителя
                    <select required value={form.mediaTypeId}
                      onChange={event => updateField('mediaTypeId', event.target.value)}>
                      <option value="" disabled>Выберите тип</option>
                      {types.map(type => <option key={type.id} value={type.id}>{type.name}</option>)}
                    </select>
                  </label>
                  {categories.length > 0 && (
                    <fieldset>
                      <legend>Категории</legend>
                      {categories.map(category => (
                        <label className="checkbox" key={category.id}>
                          <input type="checkbox" checked={form.categoryIds.includes(category.id)}
                            onChange={event => toggleCategory(category.id, event.target.checked)} />
                          {category.name}
                        </label>
                      ))}
                    </fieldset>
                  )}
                  <div className="actions">
                    <button disabled={pending} type="submit">{editing ? 'Сохранить' : 'Добавить диск'}</button>
                    {editing && <button className="secondary" disabled={pending} type="button" onClick={resetForm}>Отмена</button>}
                  </div>
                </form>
              </section>
              <details className="panel">
                <summary>Справочники</summary>
                <form onSubmit={event => addDictionaryItem(event, '/media-types', setTypes)}>
                  <label>Новый тип носителя<input name="name" required /></label>
                  <button className="secondary" disabled={pending}>Добавить тип</button>
                </form>
                <form onSubmit={event => addDictionaryItem(event, '/categories', setCategories)}>
                  <label>Новая категория<input name="name" required /></label>
                  <button className="secondary" disabled={pending}>Добавить категорию</button>
                </form>
              </details>
            </aside>
          </div>
        )}
      </main>
    </>
  );
}

createRoot(document.getElementById('root')).render(<App />);
