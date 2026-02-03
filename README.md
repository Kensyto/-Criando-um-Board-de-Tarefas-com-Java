# TaskFlow - Board de Tarefas em Java

Este projeto é uma implementação de um Board de Tarefas (estilo Kanban) desenvolvido em Java. Ele foi inspirado no exemplo da Digital Innovation One (DIO), mas utiliza nomes de classes e estruturas de dados personalizados para evitar a repetição literal do exemplo original.

## 🚀 Tecnologias Utilizadas

- **Java 21**: Linguagem de programação principal.
- **Gradle**: Ferramenta de automação de compilação e gerenciamento de dependências.
- **H2 Database**: Banco de dados em memória/arquivo para persistência rápida e fácil execução.
- **Liquibase**: Gerenciamento de migrações do banco de dados para garantir consistência do esquema.
- **Lombok**: Redução de código boilerplate (getters, setters, builders).
- **JDBC**: Para comunicação direta com o banco de dados.

## 🏗️ Estrutura do Projeto

O projeto segue uma arquitetura em camadas simples, adequada para uma aplicação CLI:

- `com.taskflow.model`: Contém as entidades de domínio (`TaskBoard`, `BoardStage`, `TaskItem`, `TaskLog`).
- `com.taskflow.repository`: Camada de persistência usando JDBC para interagir com o H2.
- `com.taskflow.service`: Camada de lógica de negócio que coordena as operações entre os repositórios.
- `com.taskflow.TaskFlowApp`: Classe principal que gerencia o menu CLI e a inicialização do banco de dados via Liquibase.

## 🛠️ Como o projeto foi construído

1.  **Configuração do Ambiente**: Inicialização do projeto Gradle com as dependências necessárias.
2.  **Modelagem do Banco de Dados**: Criação de scripts Liquibase para definir as tabelas de quadros, estágios, tarefas e histórico de movimentação.
3.  **Implementação do Modelo de Domínio**: Definição das classes Java que representam as tabelas do banco.
4.  **Camada de Persistência**: Implementação de DAOs manuais usando JDBC, permitindo controle total sobre as consultas SQL sem a complexidade de um ORM completo como Hibernate.
5.  **Camada de Serviço**: Encapsulamento da lógica de criação de quadros com estágios iniciais e movimentação de tarefas com registro automático de histórico.
6.  **Interface de Usuário (CLI)**: Desenvolvimento de um menu interativo para permitir que o usuário gerencie seus quadros e tarefas diretamente pelo console.

## 🏁 Como Executar

Para executar o projeto, você pode usar o Gradle:

```bash
./gradlew run
```

*(Nota: Certifique-se de configurar a tarefa `run` no `build.gradle.kts` ou use `java -jar` após o `build`).*

Para facilitar, adicionei a configuração de execução no Gradle.

## 📝 Funcionalidades

- Criar quadros personalizados com múltiplos estágios (ex: TODO, DOING, DONE).
- Adicionar tarefas a estágios específicos.
- Mover tarefas entre estágios.
- Visualizar o histórico de movimentação de uma tarefa.
- Listar e excluir quadros.
