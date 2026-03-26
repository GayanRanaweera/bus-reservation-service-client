# Bus Reservation Client

## Overview

Simple CLI client to interact with the Bus Reservation API.

---

## Files

* enactor-brs-client.jar
* config.properties

---

## Configuration

Edit `config.properties`:

```id="l1q9p0"
base.url=http://localhost:8080/enactor-brs/v1/api

---

## Compile (if using source)

```id="x8k2rm"
mvn clean package
```

👉 Output:

```id="2p0w7k"
target/enactor-brs-client.jar
```

---

## Run

```id="3qz1nf"
java -jar enactor-brs-client.jar
```

---

## Usage

1. Select option from menu
2. Enter inputs
3. View JSON response

---

## Notes

* API must be running
* Keep `config.properties` with JAR
* Locations: A, B, C, D

---
