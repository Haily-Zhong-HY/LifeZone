# Risk Register - LifeZone
| ID | Risk Description | Impact | Likelihood | Mitigation / Contingency Plan | Status |
| ---- | ---- | ---- | ---- | ---- | ---- |
| R01 | Front-end and back-end integration errors for post module, long debugging time | High | Medium | Use mock data for frontend development; test each API individually in Postman before connecting front-end | Open |
| R02 | Heavy coursework reduces available development time, cannot finish all extra features | Medium | High | Prioritise core functions: user login/register/reset + post browse/search/create; cut non-essential features if time runs out | Open |
| R03 | Database schema changes break existing code | Medium | Low | Backup database before schema change; update Entity and DTO together and retest old functions | Open |
| R04 | Hidden bugs found during final testing, delay schedule | Medium | Medium | Test incrementally after each feature; keep backup of working versions for rollback | Open |
| R05 | AWS deployment environment inconsistent with local, service fails after upload | High | Medium | Test API with Postman right after deployment; reserve extra time for cloud troubleshooting | Open |