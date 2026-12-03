# Final submission steps

The source, report, diagrams, presentation and narrated video are ready.
Two submission steps still require your direct involvement.

## 1. Review Sections 1.2 and 2.2

The student-author details supplied for Sections 1.2 and 2.2 are now inserted
verbatim in `Assignment2_Report_Group79.docx`. Read both sections once before
submission so you can explain every sentence in a live review.

Review the technical tables and AI Usage Log once more so the report accurately
describes your own review process.

## 2. Verify the video evidence

The finished recording is in `video-assets/demo.mp4`. It runs for 4 minutes
25 seconds at 2560 x 1440 and includes the student's spoken explanation.

## 3. Update Appendix C

The four video-content rows and the video checklist item are already marked
`Yes`. Tick the remaining submission items after packaging.

## 4. Build and package

From the project folder, run:

```powershell
.\mvnw.cmd clean test
.\package_submission.ps1
```

The packaging script creates:

```text
C:\Users\24060\Desktop\Program design\task2\P79_26365689.zip
```

It refreshes the PDF from the current Word report and refuses to package while
the student-authored placeholders remain or `demo.mp4` is missing.
