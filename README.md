# i2i Academy - Redis Caching Project (i2i-Academy-Redis-1)

This project demonstrates the fundamentals of In-Memory Data Stores by setting up a local Redis instance and RedisInsight management GUI using Docker, followed by implementing a Java client (Jedis) to perform high-volume caching operations of 10,000 serialized objects.

---

## Theoretical Knowledge

### 1. What is Redis, and why is it extremely fast compared to traditional relational databases?
Redis is an open-source, in-memory key-value data store that functions as a database, cache, and message broker. It is extremely fast compared to traditional relational databases because it keeps all data in RAM instead of reading/writing from physical disks, avoiding slow disk I/O operations and complex SQL query parsing.

### 2. What is the primary difference between caching data in Redis vs. keeping it in a standard Java HashMap?
The primary difference is that a Java HashMap lives in the application's JVM memory, making it accessible only by that specific running application process and causing it to be lost upon application restart. In contrast, Redis is a standalone, external server that allows data sharing across multiple application instances, provides data persistence options, and supports advanced data structures with expiration policies.

---

## How to Run Locally

### Prerequisites
- Java 17 (or higher) installed.
- Docker & Docker Compose installed and running on your local machine.

### 1. Start Redis and RedisInsight
Run the following command in the project directory to spin up Redis and the RedisInsight GUI in the background:
```bash
docker compose up -d
```

To verify that the containers are running:
```bash
docker compose ps
```

- **Redis DB:** Available at port `6379`.
- **RedisInsight GUI:** Available in your browser at `http://localhost:5540`.

### 2. Build and Run the Java Client
Use the Maven wrapper to build the executable fat JAR:
```bash
chmod +x mvnw
./mvnw clean package
```

Then, run the packaged JAR file:
```bash
java -jar target/redis-project-0.0.1-SNAPSHOT-jar-with-dependencies.jar
```

This will connect to the local Redis container, flush the database, insert 10,000 JSON-serialized `Person` objects using high-performance pipelining, retrieve them back, and print sample records to verify data integrity.

### 3. Stop the Containers
When finished testing, you can stop and clean up the Docker containers by running:
```bash
docker compose down
```
