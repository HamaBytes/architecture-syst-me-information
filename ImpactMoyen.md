# Impact Moyen

- Refactor the code of the lambda to have only one invocation possibly throwing a runtime exception. [java:S5778]
  - `AgenceServiceTests` (143, 8)
  - `VehiculeServiceTests` (72, 8)
- Explicitly specify the time zone by passing a ZoneId or a Clock to the .now() method. [java:S8688]
  - `GlobalExceptionHandler` (21, 30), (39, 30), (55, 30)
- Rename this bean to match the regular expression '^[a-z][a-zA-Z0-9]*$'. [java:S6830]
  - `StandardOffreStrategy` (6, 11)
  - `WeekendOffreStrategy` (6, 11)
  - `LongueDureeOffreStrategy` (6, 11)
- Replace this use of System.out by a logger. [java:S106]
  - `RapportSimulationEnteteDecorator` (21, 8)
