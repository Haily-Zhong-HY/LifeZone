# Change Log - LifeZone
CH01
Date: 2026-11-15
Change: Fixed relative path in HTML files under auth folder to resolve 404 error
Reason: Incorrect href links for CSS and page navigation
Impact: Frontend only, no backend code modified

CH02
Date: 2026-11-15
Change: Added GetQuestionRequest DTO class
Reason: Separate DTO to receive email for retrieving security question
Impact: New API added, existing login and register logic unchanged