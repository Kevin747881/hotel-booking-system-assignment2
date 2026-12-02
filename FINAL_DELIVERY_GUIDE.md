# Final submission steps

The source, report, diagrams, presentation and recording script are ready.
Two pieces still require your direct involvement.

## 1. Write Sections 1.2 and 2.2

Open `Assignment2_Report_Group79.docx` and replace both visible student-authored
placeholders in your own words. Follow `report-assets/STUDENT_AUTHORED_SECTIONS.md`.
Do not use GenAI to draft, translate or polish these two sections.

After editing the Word file, review the technical tables and AI Usage Log once
more so the report accurately describes your own review process.

## 2. Record the video

Use `video-assets/HotelBookingSystem_Demo.pptx` and
`video-assets/video_script.md`.

1. Run `.\mvnw.cmd clean test` and confirm ten tests pass.
2. Start the presentation in Presenter View.
3. Record the full screen and microphone in OBS, Windows Game Bar or PowerPoint
   recording.
4. Demonstrate sign-in, guest registration, two-step booking, check-in,
   check-out, the invoice report and data after restart.
5. Show commits `f8d8033` and `fc3a96f` and run the named regression test.
6. Keep the final recording below 10 minutes.
7. Save the file as `video-assets/demo.mp4`.

## 3. Update Appendix C

Change the four video rows in Appendix C from `To be confirmed after recording`
to `Yes`. Tick the remaining checklist items after you complete them.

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
