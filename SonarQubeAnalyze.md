# Analyse SonarQube

## Impact Important

- Replace this persistent entity with a simple POJO or DTO object. [java:S4684]
- Add at least one assertion to this test case. [java:S2699]
- Change this "try" to a try-with-resources. [java:S2093]

## Impact Moyen

- Refactor the code of the lambda to have only one invocation possibly throwing a runtime exception. [java:S5778]
- Explicitly specify the time zone by passing a ZoneId or a Clock to the .now() method. [java:S8688]
- Rename this bean to match the regular expression '^[a-z][a-zA-Z0-9]*$'. [java:S6830]
- Replace this use of System.out by a logger. [java:S106]

## Impact Faible

- Remove the 'ApiResponses' wrapper from this annotation group [java:S1710]
- Remove this unused import. [java:S1128]
- Rename this generic name to match the regular expression '^[A-Z][0-9]?$'. [java:S119]
- Remove redundant visibility modifiers from the methods of this test class. [java:S5786]
