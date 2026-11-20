# Impact Faible

- Remove the 'ApiResponses' wrapper from this annotation group [java:S1710]
  - `AgenceController` (52, 5), (62, 5), (72, 5), (83, 5), (105, 5)
- Remove this unused import. [java:S1128]
  - `AgenceServiceImpl` (11, 7)
  - `Equipment` (5, 7)
  - `BasicAgenceServiceTests` (9, 7)
- Rename this generic name to match the regular expression '^[A-Z][0-9]?$'. [java:S119]
  - `GenericServiceImpl` (8, 44)
  - `IGenericReadService` (5, 40)
  - `IGenericService` (3, 36)
  - `IGenericWriteService` (3, 41)
- Remove redundant visibility modifiers from the methods of this test class. [java:S5786]
  - `AgenceTests` (21, 13)
