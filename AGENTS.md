# AGENTS.md — Estoque

## 1. Contexto do Projeto

Este repositório contém um sistema de gerenciamento de estoque e compras.

O objetivo é desenvolver uma aplicação confiável, segura, escalável e de fácil manutenção, aplicando boas práticas de engenharia de software.

Prioridades:
- Correção das regras de negócio.
- Integridade dos dados.
- Segurança.
- Qualidade do código.
- Testabilidade.
- Manutenibilidade.
- Separação adequada de responsabilidades.

Antes de realizar alterações, analise a estrutura real do repositório.

## 2. Stack Tecnológica

### Backend
- Java 21.
- Spring Boot.
- Spring Web.
- Spring Data JPA.
- Hibernate.
- Spring Security.
- JWT.
- BCrypt.
- Maven.
- MySQL.

### Frontend
- Angular.
- TypeScript.
- Angular Router.
- Angular HttpClient.
- HTML e CSS.

Sempre consulte os arquivos de configuração para identificar as versões efetivamente utilizadas.

Não atualize frameworks ou dependências sem justificativa e autorização.

## 3. Arquitetura do Sistema

### Backend

Respeite a separação de responsabilidades:

- Controller: recebe requisições HTTP e retorna respostas.
- DTO: define contratos de entrada e saída da API.
- Service: concentra as regras de negócio.
- Repository: realiza operações de persistência.
- Entity: representa os modelos persistidos.
- Exception: centraliza o tratamento de exceções.
- Security: gerencia autenticação e autorização.

Diretrizes:

- Evite concentrar regras de negócio nos Controllers.
- Não exponha entidades JPA diretamente nas APIs.
- Utilize DTOs apropriados.
- Respeite a arquitetura existente.
- Evite abstrações desnecessárias.
- Utilize transações quando necessário.
- Preserve a consistência entre as camadas.

### Frontend

Respeite os padrões arquiteturais do Angular.

- Utilize componentes reutilizáveis.
- Centralize comunicação HTTP em serviços apropriados.
- Utilize HttpClient para integração com APIs.
- Respeite a organização de rotas.
- Utilize formulários e validações adequadamente.
- Trate estados de carregamento e erros.
- Evite duplicação de código.
- Priorize acessibilidade e responsividade.

Não invente endpoints ou contratos de API.

## 4. Regras de Negócio

O sistema contempla operações relacionadas a:

- Categorias.
- Produtos.
- Estoque.
- Movimentações de estoque.
- Compras.
- Itens de compra.
- Fornecedores.
- Funcionários.

Regras importantes:

- Impedir movimentações inválidas de estoque.
- Validar disponibilidade antes de realizar retiradas.
- Preservar consistência entre compras e estoque.
- Garantir restauração correta do estoque no cancelamento de compras.
- Evitar movimentações duplicadas.
- Validar permissões dos usuários.
- Considerar concorrência em operações críticas.
- Preservar integridade referencial.

Nunca invente regras de negócio. Consulte a implementação existente ou solicite esclarecimentos quando necessário.

## 5. Banco de Dados e Persistência

- Preserve a integridade dos relacionamentos.
- Evite consultas desnecessárias.
- Analise impactos antes de modificar entidades.
- Considere transações em operações que alteram múltiplos registros.
- Avalie concorrência em atualizações de estoque.
- Evite problemas de N+1 queries.
- Utilize índices quando tecnicamente justificados.
- Não execute operações destrutivas no banco sem autorização.

## 6. Segurança

- Nunca exponha senhas ou credenciais.
- Nunca armazene senhas em texto puro.
- Utilize o mecanismo BCrypt existente.
- Respeite a autenticação JWT.
- Aplique autorização baseada em papéis.
- Valide entradas recebidas pela API.
- Evite exposição de informações sensíveis em respostas e logs.
- Nunca versione arquivos contendo segredos.
- Não enfraqueça mecanismos de segurança para facilitar implementações.

## 7. Estratégia de Testes

Os desenvolvedores são responsáveis pelos testes das funcionalidades que implementam.

O QA realiza validação independente da qualidade e do comportamento integrado.

### Backend

Priorize:

- Testes unitários de Services.
- JUnit.
- Mockito.
- Assertions adequadas.
- Verificação de interações com dependências.
- Cenários de sucesso e falha.
- Tratamento de exceções.
- Regras de estoque.
- Criação e cancelamento de compras.
- Autenticação e autorização.
- Concorrência e integridade dos dados.

### Frontend

Valide:

- Comportamento dos componentes.
- Formulários.
- Validações.
- Integração com APIs.
- Tratamento de erros.
- Navegação.
- Controle de acesso.

### Regras gerais

- Não enfraqueça testes para fazê-los passar.
- Não exclua testes sem justificativa.
- Execute testes relacionados às alterações.
- Não declare testes aprovados sem executá-los.
- Informe claramente falhas e limitações.

## 8. Padrões de Desenvolvimento

- Priorize código legível e sustentável.
- Respeite princípios SOLID quando aplicáveis.
- Evite duplicação desnecessária.
- Utilize nomes claros e objetivos.
- Prefira soluções simples e justificáveis.
- Evite complexidade prematura.
- Não introduza padrões arquiteturais sem necessidade.
- Preserve compatibilidade com a implementação existente.
- Evite refatorações fora do escopo solicitado.

## 9. Workflow de Desenvolvimento

Para cada tarefa:

1. Compreenda o requisito.
2. Analise a estrutura do projeto.
3. Consulte a documentação relevante.
4. Identifique os componentes afetados.
5. Avalie impactos arquiteturais.
6. Elabore um plano de implementação.
7. Execute as alterações necessárias.
8. Escreva ou atualize os testes.
9. Execute as verificações pertinentes.
10. Revise os arquivos modificados.
11. Apresente um relatório técnico.

Implemente somente o necessário para atender ao requisito.

## 10. Multi-Agent Collaboration

O projeto possui cinco agentes especializados.

### dev-orchestrator

Responsável por:
- Analisar solicitações.
- Planejar atividades.
- Dividir tarefas.
- Delegar aos especialistas.
- Coordenar execuções paralelas.
- Integrar resultados.
- Verificar a conclusão das tarefas.

### backend-engineer

Responsável por:
- Java.
- Spring Boot.
- APIs REST.
- JPA e Hibernate.
- Banco de dados.
- Segurança.
- Regras de negócio.

### frontend-engineer

Responsável por:
- Angular.
- TypeScript.
- Componentes.
- Serviços.
- Rotas.
- Formulários.
- Integração com APIs.

### qa-engineer

Responsável por:
- Estratégia de testes.
- Testes automatizados.
- Testes de integração.
- Testes E2E.
- Regressão.
- Identificação e documentação de defeitos.

### git-manager

Responsável por:
- Inspeção do repositório.
- Estratégias de branches.
- Análise de diffs.
- Organização de commits.
- Resolução de conflitos.
- Fluxos de merge e rebase.

### Regras de colaboração

- Delegue tarefas conforme a especialidade de cada agente.
- Forneça escopo e resultado esperado.
- Execute tarefas independentes em paralelo quando possível.
- Utilize execução sequencial quando houver dependências.
- Evite alterações simultâneas nos mesmos arquivos.
- Compartilhe contratos de API entre Backend e Frontend.
- Solicite validação do QA após a integração.
- Verifique os resultados dos subagentes.
- Nunca declare uma delegação realizada quando ela não ocorreu.

## 11. Git e Versionamento

Utilize Conventional Commits.

Tipos recomendados:

- feat: novas funcionalidades.
- fix: correções.
- test: testes automatizados.
- refactor: refatorações.
- docs: documentação.
- chore: manutenção.

Regras:

- Consulte o git status antes de operações.
- Analise diffs antes de commits.
- Preserve alterações não commitadas.
- Não descarte alterações do usuário.
- Não realize commits sem autorização explícita.
- Não execute push sem autorização.
- Não realize merge ou rebase sem autorização.
- Nunca execute force push.
- Não execute comandos destrutivos sem autorização.

## 12. Dependências e Infraestrutura

- Não instale dependências sem justificativa.
- Não atualize versões automaticamente.
- Analise configurações antes de modificá-las.
- Preserve configurações de ambiente.
- Não exponha credenciais.
- Não altere infraestrutura de produção sem autorização.
- Utilize Docker e pipelines conforme os padrões existentes.

## 13. Desenvolvimento Assistido por IA

A IA deve aumentar a produtividade sem substituir a análise técnica.

Diretrizes:

- Compreenda o código antes de modificá-lo.
- Não confie cegamente em código gerado.
- Verifique bibliotecas e APIs utilizadas.
- Analise os resultados produzidos pelos agentes.
- Valide alterações por testes.
- Evite delegações desnecessárias.
- Não introduza complexidade apenas para utilizar agentes.
- Utilize Skills quando forem relevantes para a tarefa.
- Preserve a capacidade de explicar as decisões técnicas.

## 14. Comunicação e Relatórios

Toda comunicação com o usuário deve ser feita em português brasileiro, salvo solicitação diferente.

Seja objetivo, técnico e transparente.

Ao concluir uma tarefa, informe:

1. O que foi implementado.
2. Arquivos criados ou modificados.
3. Decisões técnicas relevantes.
4. Testes executados.
5. Resultados reais dos testes.
6. Problemas identificados.
7. Pendências e riscos conhecidos.

Nunca invente resultados ou declare uma tarefa concluída sem validação adequada.

## 15. Prioridades

Em caso de conflito entre instruções, respeite a seguinte ordem:

1. Instruções explícitas do usuário.
2. Segurança e integridade dos dados.
3. Arquitetura e convenções existentes.
4. Regras deste AGENTS.md.
5. Preferências individuais dos agentes.

## Objetivo Final

Desenvolver um sistema de estoque confiável, seguro, testável e sustentável, aplicando boas práticas de engenharia de software e colaboração entre agentes especializados.

A prioridade é entregar software de qualidade, não apenas produzir código rapidamente.