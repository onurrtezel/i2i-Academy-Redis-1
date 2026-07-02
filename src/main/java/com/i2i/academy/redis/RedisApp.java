package com.i2i.academy.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.i2i.academy.redis.model.Person;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.Pipeline;
import redis.clients.jedis.Response;

import java.util.ArrayList;
import java.util.List;

public class RedisApp {

    private static final String REDIS_HOST = "localhost";
    private static final int REDIS_PORT = 6379;
    private static final int TOTAL_RECORDS = 10000;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("STARTING REDIS HIGH-VOLUME CACHING DEMONSTRATION");
        System.out.println("============================================================");

        // 1. Establish connection to Redis
        try (Jedis jedis = new Jedis(REDIS_HOST, REDIS_PORT)) {
            System.out.println("Successfully connected to Redis at " + REDIS_HOST + ":" + REDIS_PORT);

            // Flush database to ensure a clean benchmark run
            jedis.flushAll();
            System.out.println("Redis database flushed successfully.\n");

            // 2. Generate 10,000 dummy Person objects
            List<Person> dummyPeople = new ArrayList<>();
            for (int i = 1; i <= TOTAL_RECORDS; i++) {
                dummyPeople.add(new Person(
                        String.valueOf(i),
                        "User_" + i,
                        20 + (i % 60) // age range 20 to 79
                ));
            }

            // 3. Pipelined insertion of 10,000 objects
            System.out.println("Inserting " + TOTAL_RECORDS + " Person objects into Redis using Jedis Pipeline...");
            long insertStartTime = System.currentTimeMillis();

            try (Pipeline pipeline = jedis.pipelined()) {
                for (Person person : dummyPeople) {
                    String jsonString = objectMapper.writeValueAsString(person);
                    pipeline.set("person:" + person.getId(), jsonString);
                }
                pipeline.sync();
            }

            long insertEndTime = System.currentTimeMillis();
            double insertDuration = (insertEndTime - insertStartTime) / 1000.0;
            System.out.printf("Successfully inserted %d records in %.3f seconds.\n\n", TOTAL_RECORDS, insertDuration);

            // 4. Pipelined retrieval of 10,000 objects
            System.out.println("Retrieving " + TOTAL_RECORDS + " Person objects from Redis using Jedis Pipeline...");
            long retrieveStartTime = System.currentTimeMillis();

            List<Response<String>> pipelinedResponses = new ArrayList<>();
            try (Pipeline pipeline = jedis.pipelined()) {
                for (int i = 1; i <= TOTAL_RECORDS; i++) {
                    pipelinedResponses.add(pipeline.get("person:" + i));
                }
                pipeline.sync();
            }

            // Deserialize retrieved objects
            List<Person> retrievedPeople = new ArrayList<>();
            for (Response<String> response : pipelinedResponses) {
                String jsonString = response.get();
                if (jsonString != null) {
                    retrievedPeople.add(objectMapper.readValue(jsonString, Person.class));
                }
            }

            long retrieveEndTime = System.currentTimeMillis();
            double retrieveDuration = (retrieveEndTime - retrieveStartTime) / 1000.0;
            System.out.printf("Successfully retrieved %d records in %.3f seconds.\n\n", retrievedPeople.size(), retrieveDuration);

            // 5. Print a few sample records to verify data integrity
            System.out.println("------------------------------------------------------------");
            System.out.println("VERIFYING RETRIEVED SAMPLE DATA:");
            System.out.println("------------------------------------------------------------");
            int[] sampleIndices = {0, 999, 4999, 9999}; // 1st, 1000th, 5000th, and 10000th records
            for (int index : sampleIndices) {
                if (index < retrievedPeople.size()) {
                    System.out.println("Index [" + index + "] -> " + retrievedPeople.get(index));
                }
            }
            System.out.println("------------------------------------------------------------");
            System.out.println("Demonstration completed successfully!");
            System.out.println("============================================================");

        } catch (Exception e) {
            System.err.println("An error occurred during Redis operations:");
            e.printStackTrace();
        }
    }
}
