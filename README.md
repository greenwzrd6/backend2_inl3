# Theater application

## Dependencies
To run this program you need `Java 21` and to run the scripts you need `maven 3.6.3` or later (preferably `maven 3.9.x`)

## How to run

> **Always be in the root directory when running the scripts** Don't turn off the terminal where the script is running.

### Unix (Linux / macOS)

```bash
chmod +x run.sh
./run.sh
```

### Windows

```bat
run.bat
```

## Remove the created file database

### Unix (Linux / macOS)

```bash
chmod +x remove_database.sh
./remove_database.sh
```

### Windows

```bat
remove_database.bat
```

## How to use the application

When you have started the application you can go to the url for initialization of the data (see urls below).
Then you can use the drop downs and buttons on the home page to see if a seat is available or not.

## URLs

| Function | HTTP | URL |
|---|---|---|
| Home page | `GET` | `http://localhost:8080/` |
| Initialize data | `GET` | `http://localhost:8080/bootstrap` |

## Database

To test the database you can use H2-Console
You go to the start page with the url below and login with the following information
<img width="577" height="412" alt="bild" src="https://github.com/user-attachments/assets/7f7de85a-9422-45a1-a289-cb7549b01b42" />


| H2-Console | `http://localhost:8080/h2-console/` |
