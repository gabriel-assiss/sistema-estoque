

\---

name: spring-boot-api

description: Procedimento para analisar, desenvolver, modificar e testar APIs REST utilizando Java, Spring Boot, Spring Data JPA e Spring Security. Utilize ao implementar endpoints, regras de negócio, persistência ou autenticação no backend.

\---



\# Spring Boot API Development



\## Objetivo



Orientar o desenvolvimento de funcionalidades backend seguindo a arquitetura e os padrões existentes no projeto.



\## Quando utilizar



\- Criação ou modificação de endpoints REST.

\- Implementação de regras de negócio.

\- Criação ou alteração de entidades e relacionamentos.

\- Implementação de Services e Repositories.

\- Implementação de autenticação e autorização.

\- Correção de problemas de persistência.



\## Procedimento



\### 1. Análise



Antes de implementar:



\- Leia a estrutura do projeto.

\- Identifique as camadas envolvidas.

\- Examine entidades, DTOs, Services, Repositories e Controllers existentes.

\- Consulte as regras de negócio relacionadas.

\- Identifique dependências e possíveis impactos.



Não comece modificando arquivos antes de compreender o contexto.



\### 2. Planejamento



\- Identifique o comportamento esperado.

\- Defina quais componentes precisam ser criados ou modificados.

\- Verifique contratos de API existentes.

\- Identifique possíveis cenários de erro.

\- Evite alterações desnecessárias.



\### 3. Implementação



Siga os padrões existentes do projeto.



Considere:



\- Java e Spring Boot.

\- Spring Data JPA e Hibernate.

\- DTOs para entrada e saída.

\- Bean Validation.

\- Separação entre Controller, Service e Repository.

\- Tratamento centralizado de exceções.

\- Spring Security e JWT quando necessário.

\- Transações para operações que envolvam consistência de dados.



Não crie abstrações desnecessárias.



\### 4. Persistência



\- Verifique relacionamentos entre entidades.

\- Avalie operações que modificam múltiplos registros.

\- Evite consultas desnecessárias.

\- Considere concorrência em operações críticas.

\- Preserve a integridade dos dados.



\### 5. Testes



\- Escreva testes unitários para regras de negócio.

\- Utilize JUnit e Mockito conforme os padrões existentes.

\- Teste cenários de sucesso e falha.

\- Verifique chamadas a dependências quando necessário.

\- Execute os testes relacionados à implementação.



\### 6. Revisão



Antes de concluir:



\- Revise os arquivos modificados.

\- Verifique possíveis regressões.

\- Confirme a consistência dos contratos REST.

\- Verifique se os testes foram executados.

\- Não declare testes como aprovados sem executá-los.



\## Relatório final



Apresente:



1\. Funcionalidade implementada.

2\. Arquivos criados ou modificados.

3\. Decisões técnicas.

4\. Testes executados e respectivos resultados.

5\. Problemas conhecidos ou pendências.



