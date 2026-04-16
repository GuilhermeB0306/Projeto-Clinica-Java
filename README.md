# 🏥 Sistema de Clínica Médica

Sistema desktop para gerenciamento de clínica médica desenvolvido em **Java**, com integração a banco de dados **MySQL**, voltado para simular o funcionamento de um ambiente clínico real.

---

## 📌 Sobre o Projeto

Este sistema foi desenvolvido com fins acadêmicos, com o objetivo de representar de forma prática a estrutura e as operações de uma clínica médica.

A aplicação permite o gerenciamento completo das principais entidades envolvidas no contexto clínico, incluindo pacientes, médicos, funcionários, ambulatórios e consultas, além de oferecer suporte à geração de relatórios para análise dos dados.

O projeto busca aplicar conceitos fundamentais de desenvolvimento de software, integração com banco de dados e organização em camadas, simulando um sistema próximo de um cenário real.

---

## 🚀 Funcionalidades

O sistema contempla funcionalidades essenciais para o gerenciamento de uma clínica médica, organizadas nas seguintes categorias:

### 📋 Cadastros

Permite o registro e manutenção das principais entidades do sistema:

* Médicos
* Pacientes
* Funcionários
* Ambulatórios
* Consultas médicas

### 🔄 Operações

Inclui funcionalidades relacionadas à dinâmica do sistema:

* Agendamento de consultas entre médicos e pacientes
* Remarcação de consultas já existentes
* Cancelamento de consultas com base em médico ou horário
* Consulta individual de informações cadastradas

### 📊 Relatórios

Disponibiliza consultas analíticas a partir dos dados armazenados:

* Listagem completa de consultas médicas
* Identificação de ambulatórios com maior capacidade sem atendimento médico
* Funcionários com salários acima de determinado departamento
* Distribuição de salários por departamento
* Médicos com consultas em datas específicas
* Relação entre médicos e pacientes atendidos
* Análise de idade dos médicos com agrupamentos
* Média de capacidade dos ambulatórios por andar
* Pacientes com consultas anteriores a uma determinada data

---

## 🛠️ Tecnologias Utilizadas

O sistema foi desenvolvido utilizando as seguintes tecnologias:

* **Java** – linguagem principal da aplicação
* **MySQL** – sistema de gerenciamento de banco de dados relacional
* **JDBC** – acesso direto ao banco de dados, sem utilização de frameworks ORM
* **JavaFX** – construção da interface gráfica desktop

---

## 🧠 Conceitos Aplicados

Durante o desenvolvimento, foram aplicados diversos conceitos importantes da área de engenharia de software:

* Programação Orientada a Objetos (POO)
* Modelagem e normalização de banco de dados relacional
* Manipulação de dados via JDBC (sem uso de ORM)
* Controle de transações no banco de dados (COMMIT e ROLLBACK)
* Utilização de **procedures** e **views** para encapsulamento de lógica no banco
* Aplicação do padrão de projeto **DAO (Data Access Object)**
* Separação de responsabilidades entre camadas da aplicação
* Integração entre interface gráfica e camada de persistência

---

## 🖥️ Interface

A aplicação possui interface gráfica desktop desenvolvida com **JavaFX**, organizada em telas específicas para cada entidade do sistema.

A navegação permite ao usuário realizar operações de forma intuitiva, incluindo cadastro, consulta, atualização e remoção de dados, além da visualização de relatórios.

---

## 👥 Desenvolvimento

O projeto foi desenvolvido em dupla, com divisão de responsabilidades entre backend e frontend:

* **Banco de dados e persistência (Minha responsabilidade):**
  Responsável pela modelagem do banco de dados, criação das tabelas, aplicação das regras de normalização, desenvolvimento de procedures e views, além da implementação da camada de acesso a dados (DAO) e integração com a aplicação.

* **Interface e controle(Responsabilidade do outro integrante):**
  Responsável pela implementação das controllers e desenvolvimento das interfaces gráficas utilizando JavaFX.

---

## 📄 Observação

Este projeto foi desenvolvido para fins acadêmicos, com o objetivo de consolidar conhecimentos em desenvolvimento de sistemas, banco de dados e integração entre camadas de software, simulando um sistema de gestão clínica em um contexto realista.
