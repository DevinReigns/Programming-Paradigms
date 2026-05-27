# Running the Project

## 1. Start the backend
```bash
cd backend
mvn clean package
java -jar target/testlang-demo-0.0.1-SNAPSHOT.jar
```

## 2. Generate tests from a DSL file
```bash
mvn -q exec:java -Dexec.mainClass="dsl.Main" \
  -Dexec.args="examples/example.test generated/GeneratedTests.java"
cp generated/GeneratedTests.java src/test/java/dsl/generated/
```

## 3. Run the JUnit suite
```bash
mvn test -Dtest=dsl.generated.GeneratedTests
```
