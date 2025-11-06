# Kanban Board Backend

Sistema de gerenciamento de projetos Kanban com API GraphQL para controle de projetos, responsáveis e secretarias.

## Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.5.7**
  - Spring Web
  - Spring Data JPA
  - Spring GraphQL
  - Spring Boot Actuator
- **H2 Database** (in-memory, modo MySQL)
- **GraphQL** para API
- **Lombok** para redução de boilerplate
- **Maven** para gerenciamento de dependências
- **JUnit 5** e **Mockito** para testes
- **JaCoCo** para cobertura de código
- **Docker** para containerização

## Funcionalidades

- Gerenciamento completo de Projetos com estados (INICIAR, ANDAMENTO, ATRASADO, CONCLUIDO)
- Máquina de estados para transições de status
- Gerenciamento de Responsáveis e Secretarias
- Indicadores e métricas:
  - Média de dias de atraso por status
  - Quantidade de projetos por status
  - Projetos por secretaria
  - Resumo geral do sistema
- Paginação e filtros
- Cálculo automático de percentual de tempo restante

## Requisitos

- Java 17 ou superior
- Maven 3.6+ (ou usar o Maven wrapper incluído)
- Docker (opcional, para containerização)

## Executando Localmente

### Com Maven

```bash
./mvnw spring-boot:run
```

### Executando os Testes

```bash
./mvnw test
```

### Gerando Relatório de Cobertura

```bash
./mvnw verify
```

O relatório será gerado em: `target/site/jacoco/index.html`

## Docker

### Construir a Imagem Docker

```bash
docker build -t kanban-board-backend .
```

### Executar o Container

```bash
docker run -p 8080:8080 kanban-board-backend
```

### Executar com Volume Persistente (opcional)

```bash
docker run -p 8080:8080 -v kanban-data:/app/database kanban-board-backend
```

## Acessando a Aplicação

Após iniciar a aplicação, os endpoints estarão disponíveis em:

- **GraphQL**: `http://localhost:8080/graphql`
- **H2 Console**: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:kanban`
  - Username: `sa`
  - Password: `root`
- **Actuator**: `http://localhost:8080/actuator`

## Testando com Postman

A collection do Postman está disponível na pasta `postman/` na raiz do projeto.

### Importar a Collection

1. Abra o Postman
2. Clique em **Import**
3. Selecione o arquivo da collection em `postman/`
4. A collection será importada com todas as queries e mutations prontas para uso

### Exemplos de Queries Disponíveis

A collection inclui exemplos de:
- Listagem de projetos, responsáveis e secretarias
- Criação e atualização de entidades
- Alteração de status de projetos
- Consultas de indicadores
- Resumo geral do sistema

## Estrutura do Banco de Dados

O banco de dados é inicializado automaticamente com dados de exemplo através dos scripts:
- `src/main/resources/db/create_tables.sql`
- `src/main/resources/db/insert_data.sql`

## Arquitetura

O projeto segue uma arquitetura em camadas:

- **Controller**: Manipula requisições GraphQL
- **Service**: Lógica de negócio
- **Repository**: Acesso a dados via Spring Data JPA
- **Model**: Entidades JPA
- **DTO**: Objetos de transferência de dados
- **Mapper**: Conversão entre entidades e DTOs
- **Exception Handling**: Tratamento centralizado de erros
- **Configuration**: Configurações da aplicação

## Máquina de Estados

Os projetos seguem transições de status válidas:

- **INICIAR** → ANDAMENTO, ATRASADO, CONCLUIDO
- **ANDAMENTO** → INICIAR, CONCLUIDO
- **ATRASADO** → CONCLUIDO
- **CONCLUIDO** → ANDAMENTO, ATRASADO

Qualquer transição inválida retorna erro 400 com mensagem descritiva.

## Indicadores

O sistema oferece 4 endpoints de indicadores:

1. Média de dias de atraso agrupada por status
2. Contagem de projetos por status
3. Distribuição de projetos por secretaria
4. Visão consolidada do sistema - Resumo Geral

## Tratamento de Erros

A API retorna erros estruturados no formato GraphQL:

- **400** - Erros de validação (transição de status inválida)
- **404** - Entidade não encontrada
- **500** - Erro interno do servidor

Exemplo de resposta de erro:
```json
{
  "errors": [{
    "message": "Projeto com ID 999 não encontrado",
    "extensions": {
      "status": 404,
      "message": "Projeto com ID 999 não encontrado"
    }
  }]
}
```

## Configuração

As configurações principais estão em `src/main/resources/application.yaml`:

- Porta do servidor: 8080
- Banco de dados H2 em memória
- GraphiQL desabilitado
- Inicialização automática do schema

