# Comandos de Execução

## Backend Spring Boot

Compilar e empacotar:

```bash
mvn clean package
```

Executar a aplicação:

```bash
java -jar target/sistema-java-modernizado-1.0.0-SNAPSHOT.jar
```

Executar sem testes:

```bash
mvn -DskipTests clean package
```

Rodar em desenvolvimento:

```bash
mvn spring-boot:run
```

## Backend com Docker

```bash
cp .env.example .env
# preencha as variáveis de banco no arquivo .env

docker build -t sistema-java-modernizado:local .
docker run --rm -p 8080:8080 --env-file .env sistema-java-modernizado:local
```

Também é possível passar as variáveis diretamente com `-e SPRING_DATASOURCE_URL=... -e SPRING_DATASOURCE_USERNAME=... -e SPRING_DATASOURCE_PASSWORD=...`.

## Frontend React

```bash
cd frontend
npm install
npm run dev
```

Para configurar o endpoint:

```bash
cp frontend/.env.example frontend/.env
```

Depois ajuste `VITE_API_BASE_URL` para o gateway do APIM ou, se estiver localmente, para o backend alvo.