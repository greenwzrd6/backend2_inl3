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

## Remove the created filedatabase

### Unix (Linux / macOS)

```bash
chmod +x remove_database.sh
./remove_database.sh
```

### Windows

```bat
remove_database.bat
```


## URLs

| Function | HTTP | URL |
|---|---|---|
| Home page | `GET` | `http://localhost:8080/` |
| Initialize data | `GET` | `http://localhost:8080/bootstrap` |