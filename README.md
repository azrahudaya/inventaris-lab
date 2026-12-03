![java 17](https://img.shields.io/badge/java-17-1f6f5c?style=flat-square&logo=openjdk&logoColor=white)
![hibernate 6.6](https://img.shields.io/badge/hibernate-6.6-1f6f5c?style=flat-square&logo=hibernate&logoColor=white)
![maven](https://img.shields.io/badge/build-maven-1f6f5c?style=flat-square&logo=apachemaven&logoColor=white)
![license MIT](https://img.shields.io/badge/license-MIT-1f6f5c?style=flat-square)

# Inventaris Lab

Desktop inventory app for a campus lab. Java Swing for the interface, Hibernate ORM for persistence, H2 for a database that works without setup. Every table operation runs through a Hibernate session; there is no hand-written SQL in the application code.

Course project for Rekayasa Perangkat Lunak 2, Universitas Gunadarma.

## Screenshots

![Item list](docs/screenshots/barang.png)

Item list with a row selected. Search, category filter, and sortable columns.

![Add item dialog](docs/screenshots/tambah-barang.png)

Add item form. Category comes from existing rows, item code must be unique.

![Category page](docs/screenshots/kategori.png)

Categories with a live item count per category.

## Features

- CRUD for items: code, name, category, stock, unit, location, condition, entry date.
- CRUD for categories, guarded: a category that still holds items cannot be deleted.
- Search by code or name, filter by category, sort any column.
- Validation for unique code, non-negative stock, and date format.
- Empty, loading, and failure states on both pages.
- Keyboard: Ctrl+N add, Ctrl+F search, Delete remove, Esc close dialog.

## Stack

| Layer | Choice |
|---|---|
| Language | Java 17 |
| UI | Swing |
| ORM | Hibernate ORM 6.6 |
| Database | H2 (default), MySQL (optional) |
| Build | Maven |

## Run

Requires JDK 17 or newer.

```bash
mvn clean package
java -jar target/inventaris-lab.jar
```

Or open the folder in NetBeans as a Maven project and press Run.

The H2 database is created at `data/inventaris.mv.db` on first launch. Sixteen sample items in five categories are inserted only when the item table is empty.

To use MySQL, set the user and password in `src/main/resources/hibernate-mysql.cfg.xml`, then:

```bash
java -Ddb=mysql -jar target/inventaris-lab.jar
```

## Structure

```
src/main/java/id/ac/gunadarma/nicky/inventaris
  model/    Barang, Kategori, Kondisi
  dao/      BarangDao, KategoriDao
  config/   HibernateUtil, SeedData
  ui/       MainFrame, panels, dialogs, theme
src/test/java   CRUD test on in-memory H2
docs/           report and screenshots
```

## Tests

```bash
mvn test
```

One test walks the full CRUD path on an in-memory H2 database, separate from application data.

## Report

`docs/Laporan_Project_RPL2_Nicky_Jonathan_Purba_51423102.pdf`

## Author

<a href="https://github.com/azrahudaya"><img src="https://github.com/azrahudaya.png?size=48" width="48" alt="Nicky Jonathan Purba" /> <sub><b>Nicky Jonathan Purba</b> · 51423102 · 4IA13</sub></a>

## License

MIT. See [LICENSE](LICENSE).
