# Atelier 10 — Programmation orientée aspect (Spring AOP)

L'aspect `ServiceLoggingAspect` centralise la journalisation des méthodes publiques des classes `*ServiceImpl`. Son pointcut est limité au package `tn.esprit.autoloc.service.impl` : les contrôleurs, repositories et tâches planifiées ne sont pas interceptés.

## Advices utilisés

| Advice | Rôle dans l'aspect |
|---|---|
| `@Before` | Journalise l'entrée dans la méthode du service. |
| `@Around` | Laisse la méthode s'exécuter et mesure sa durée, y compris si elle échoue. |
| `@AfterReturning` | Journalise le type du résultat après un retour normal, sans écrire les données métier dans les logs. |
| `@AfterThrowing` | Journalise l'échec et la trace de l'exception, puis laisse l'exception remonter normalement. |
| `@After` | Journalise la sortie dans tous les cas, comme un bloc `finally`. |

Les messages sont écrits au niveau `INFO` ou `ERROR` via SLF4J. Le niveau `INFO` du package `tn.esprit.autoloc` est déjà activé dans `application.properties`. La dépendance `spring-boot-starter-aop` active l'interception Spring.

## Code source ajouté

La classe complète de l'aspect est [ServiceLoggingAspect.java](../src/main/java/tn/esprit/autoloc/aop/ServiceLoggingAspect.java). Elle constitue le code source de configuration et d'instrumentation demandé pour cet atelier.

## Vérification

Le test d'intégration `AutoLocApiIntegrationTest` vérifie que le service injecté est bien un proxy AOP Spring, puis exerce les opérations API qui traversent la couche service.

```powershell
mvn test
```

Au démarrage de l'application ou pendant l'exécution des tests, les entrées, sorties, durées et erreurs des méthodes des services sont visibles dans la console. L'aspect ne modifie ni les valeurs retournées ni les exceptions métier.
