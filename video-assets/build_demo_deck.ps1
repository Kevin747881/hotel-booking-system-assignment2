$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

$root = Split-Path -Parent $PSScriptRoot
$slideDir = Join-Path $PSScriptRoot 'slides'
$outputPptx = Join-Path $PSScriptRoot 'HotelBookingSystem_Demo.pptx'
New-Item -ItemType Directory -Path $slideDir -Force | Out-Null

function Color-Rgb([int]$red, [int]$green, [int]$blue) {
    return $red + ($green * 256) + ($blue * 65536)
}

function Set-Background($slide, [int]$color) {
    $slide.FollowMasterBackground = 0
    $slide.Background.Fill.Visible = -1
    $slide.Background.Fill.Solid()
    $slide.Background.Fill.ForeColor.RGB = $color
}

function Add-Text(
    $slide,
    [string]$text,
    [double]$left,
    [double]$top,
    [double]$width,
    [double]$height,
    [double]$size,
    [int]$color,
    [bool]$bold = $false,
    [string]$font = 'Aptos',
    [int]$alignment = 1,
    [double]$spaceAfter = 6
) {
    $shape = $slide.Shapes.AddTextbox(1, $left, $top, $width, $height)
    $shape.TextFrame.MarginLeft = 0
    $shape.TextFrame.MarginRight = 0
    $shape.TextFrame.MarginTop = 0
    $shape.TextFrame.MarginBottom = 0
    $shape.TextFrame.WordWrap = -1
    $range = $shape.TextFrame.TextRange
    $range.Text = $text
    $range.Font.Name = $font
    $range.Font.Size = $size
    $range.Font.Bold = if ($bold) { -1 } else { 0 }
    $range.Font.Color.RGB = $color
    $range.ParagraphFormat.Alignment = $alignment
    $range.ParagraphFormat.SpaceAfter = $spaceAfter
    return $shape
}

function Add-PictureContained(
    $slide,
    [string]$path,
    [double]$left,
    [double]$top,
    [double]$width,
    [double]$height,
    [string]$alt
) {
    Add-Type -AssemblyName System.Drawing
    $image = [System.Drawing.Image]::FromFile($path)
    try {
        $scale = [Math]::Min($width / $image.Width, $height / $image.Height)
        $drawWidth = $image.Width * $scale
        $drawHeight = $image.Height * $scale
        $drawLeft = $left + (($width - $drawWidth) / 2)
        $drawTop = $top + (($height - $drawHeight) / 2)
        $shape = $slide.Shapes.AddPicture($path, 0, -1, $drawLeft, $drawTop, $drawWidth, $drawHeight)
        $shape.AlternativeText = $alt
        return $shape
    } finally {
        $image.Dispose()
    }
}

function Add-StandardHeader($slide, [string]$title, [string]$number) {
    Set-Background $slide (Color-Rgb 247 247 244)
    Add-Text $slide $title 62 36 800 50 32 (Color-Rgb 15 23 42) $true | Out-Null
    Add-Text $slide ('0' + $number) 884 42 30 26 12 (Color-Rgb 212 164 76) $true 'Aptos' 3 | Out-Null
}

function Add-Notes($slide, [string]$notes) {
    try {
        $body = $slide.NotesPage.Shapes.Placeholders(2)
        $body.TextFrame.TextRange.Text = $notes
        $body.TextFrame.TextRange.Font.Name = 'Aptos'
        $body.TextFrame.TextRange.Font.Size = 14
    } catch {
        # Notes are also provided in the standalone recording script.
    }
}

$powerPoint = New-Object -ComObject PowerPoint.Application
try {
    $powerPoint.Visible = -1
    $presentation = $powerPoint.Presentations.Add()
    $presentation.PageSetup.SlideWidth = 960
    $presentation.PageSetup.SlideHeight = 540

    $navy = Color-Rgb 15 23 42
    $ink = Color-Rgb 30 41 59
    $muted = Color-Rgb 100 116 139
    $gold = Color-Rgb 212 164 76
    $surface = Color-Rgb 255 255 255
    $line = Color-Rgb 226 232 240
    $green = Color-Rgb 22 128 91
    $red = Color-Rgb 190 55 55

    # Slide 1
    $slide = $presentation.Slides.Add(1, 12)
    Set-Background $slide $navy
    Add-Text $slide 'HBS' 72 58 88 42 20 $gold $true | Out-Null
    Add-Text $slide 'Hotel Booking System' 72 170 760 92 48 $surface $true 'Aptos Display' | Out-Null
    Add-Text $slide 'Assignment 2: Swing GUI, Derby and JUnit 4' 72 270 700 42 22 (Color-Rgb 203 213 225) | Out-Null
    Add-Text $slide 'COMP603 / ENSE600  |  Group 79  |  Wang Linkai 26365689' 72 472 720 26 13 (Color-Rgb 148 163 184) | Out-Null
    Add-Notes $slide '0:00-0:35. Introduce the same hotel topic from Project 1. State that Project 2 adds a Swing GUI, embedded Derby persistence, DAOs and JUnit 4 tests.'

    # Slide 2
    $slide = $presentation.Slides.Add(2, 12)
    Add-StandardHeader $slide 'Project 2 extension' '2'
    Add-Text $slide 'Same hotel topic, stronger technical foundation' 64 116 420 40 21 $ink $true | Out-Null
    Add-Text $slide "Project 1 supplied the room, guest, booking, invoice and report rules.`n`nProject 2 adds a desktop staff workspace, embedded persistence and transaction-safe service operations.`n`nThe GUI calls services. Services call DAO interfaces. JDBC remains in the data-access layer." 64 174 400 200 17 $muted $false 'Aptos' 1 10 | Out-Null
    Add-PictureContained $slide (Join-Path $root 'report-assets\screenshots\dashboard.png') 506 128 392 250 'Dashboard screenshot' | Out-Null
    Add-Text $slide '10 JUnit 4 tests pass through Maven' 64 405 410 34 17 $green $true | Out-Null
    Add-Text $slide 'Derby database created automatically on first launch' 506 395 380 56 15 $muted | Out-Null
    Add-Notes $slide '0:35-1:35. Show that this is a direct extension of Project 1. Point to the dashboard screenshot and explain that the live totals come from Derby. Mention the default build and run rules.'

    # Slide 3
    $slide = $presentation.Slides.Add(3, 12)
    Add-StandardHeader $slide 'Booking workflow' '3'
    Add-Text $slide 'STEP 1  Select guest' 64 110 350 24 12 $gold $true | Out-Null
    Add-Text $slide 'STEP 2  Choose dates and room' 506 110 390 24 12 $gold $true | Out-Null
    Add-PictureContained $slide (Join-Path $root 'report-assets\screenshots\booking-step-1.png') 64 146 390 285 'Guest selection screenshot' | Out-Null
    Add-PictureContained $slide (Join-Path $root 'report-assets\screenshots\booking-step-2.png') 498 146 390 285 'Room availability screenshot' | Out-Null
    Add-Text $slide 'The first step finds the guest. The second step evaluates dates and room type through BookingService before creating the reservation.' 94 458 772 40 17 $ink | Out-Null
    Add-Notes $slide '1:35-2:35. Open New booking. Search for a guest, continue to the second step, choose dates and room type, and call Find available rooms. Explain that availability and conflict rules stay in BookingService.'

    # Slide 4
    $slide = $presentation.Slides.Add(4, 12)
    Add-StandardHeader $slide 'Architecture and persistence' '4'
    Add-PictureContained $slide (Join-Path $root 'report-assets\diagrams\architecture.png') 58 116 520 250 'Layered architecture diagram' | Out-Null
    Add-PictureContained $slide (Join-Path $root 'report-assets\diagrams\database_schema.png') 622 108 286 238 'Derby schema diagram' | Out-Null
    Add-Text $slide 'Swing views' 64 388 160 25 14 $ink $true | Out-Null
    Add-Text $slide 'Application services' 244 388 185 25 14 $ink $true | Out-Null
    Add-Text $slide 'DAO interfaces and JDBC' 450 388 205 25 14 $ink $true | Out-Null
    Add-Text $slide 'DatabaseManager owns the shared embedded connection. BookingService uses one transaction for booking, room and invoice changes.' 64 430 820 46 16 $muted | Out-Null
    Add-Notes $slide '2:35-3:45. Explain the separation of concerns. Use MainFrame and BookingDialog on top, services in the middle, DAO contracts and JDBC below, and DatabaseManager for Derby. Point out the five tables and the overlap condition.'

    # Slide 5
    $slide = $presentation.Slides.Add(5, 12)
    Add-StandardHeader $slide 'JUnit 4 test coverage' '5'
    Add-Text $slide '10 meaningful tests  |  0 failures' 64 108 640 38 20 $green $true | Out-Null
    $rows = 6
    $columns = 3
    $tableShape = $slide.Shapes.AddTable($rows, $columns, 64, 166, 828, 244)
    $table = $tableShape.Table
    $values = @(
        @('Area', 'Evidence', 'Result'),
        @('Authentication and guest data', 'AuthServiceTest; GuestServiceTest', 'PASS'),
        @('Booking overlap boundaries', 'Adjacent, contained and late-portion overlap tests', 'PASS'),
        @('Check-out and billing', 'Room charge + 5% service + 10% tax', 'PASS'),
        @('Invalid dates and maintenance', 'Validation and availability filtering', 'PASS'),
        @('Derby persistence', 'Schema bootstrap; independent DAO read/update/delete', 'PASS')
    )
    for ($row = 1; $row -le $rows; $row++) {
        $table.Rows.Item($row).Height = 36
        for ($column = 1; $column -le $columns; $column++) {
            $cell = $table.Cell($row, $column)
            $cell.Shape.TextFrame.TextRange.Text = $values[$row - 1][$column - 1]
            $cell.Shape.TextFrame.TextRange.Font.Name = 'Aptos'
            $cell.Shape.TextFrame.TextRange.Font.Size = if ($row -eq 1) { 14 } else { 13 }
            $cell.Shape.TextFrame.TextRange.Font.Bold = if ($row -eq 1) { -1 } else { 0 }
            $cell.Shape.TextFrame.TextRange.Font.Color.RGB = if ($row -eq 1) { $surface } else { $ink }
            $cell.Shape.TextFrame.TextRange.ParagraphFormat.Alignment = if ($column -eq 2) { 1 } else { 2 }
            $cell.Shape.Fill.ForeColor.RGB = if ($row -eq 1) { $navy } elseif ($row % 2 -eq 0) { (Color-Rgb 248 250 252) } else { $surface }
            $cell.Shape.TextFrame.VerticalAnchor = 3
        }
    }
    Add-Text $slide 'Run:  .\mvnw.cmd clean test' 64 440 360 30 15 $muted $false 'Consolas' | Out-Null
    Add-Notes $slide '3:45-4:45. Show the test categories and point out ten tests total. Explain that they cover both Derby persistence and key business rules, including normal, invalid and boundary cases.'

    # Slide 6
    $slide = $presentation.Slides.Add(6, 12)
    Add-StandardHeader $slide 'AI defect in overlap detection' '6'
    Add-Text $slide 'BEFORE  Inclusive comparison and reversed dates' 64 108 520 30 15 $red $true | Out-Null
    Add-Text $slide "check_in <= new_check_in`nAND check_out >= new_check_out" 64 150 392 84 18 $red $true 'Consolas' 1 3 | Out-Null
    Add-Text $slide 'A stay starting earlier and ending inside the new range slipped through.' 64 248 390 70 16 $ink | Out-Null
    Add-Text $slide 'AFTER  Half-open interval' 506 108 400 30 15 $green $true | Out-Null
    Add-Text $slide "check_in < new_check_out`nAND check_out > new_check_in" 506 150 392 84 18 $green $true 'Consolas' 1 3 | Out-Null
    Add-Text $slide 'Adjacent stays remain allowed, while real overlaps are rejected.' 506 248 390 70 16 $ink | Out-Null
    Add-Text $slide 'Failing regression test' 64 344 250 24 13 $muted $true | Out-Null
    Add-Text $slide 'rejectsLatePortionOverlapWhenExistingStayEndsInsideNewRange' 64 376 790 34 16 $ink $true 'Consolas' | Out-Null
    Add-Text $slide 'Tests exposing defect: f8d8033     Fix: fc3a96f     Result: 10/10 pass' 64 440 800 26 15 $gold $true | Out-Null
    Add-Notes $slide '4:45-6:05. Show the before and after SQL. Explain that the first query used the wrong comparison and parameters. Run the named regression test at commit f8d8033 to show failure, then show commit fc3a96f and rerun all ten tests to show success.'

    # Slide 7
    $slide = $presentation.Slides.Add(7, 12)
    Add-StandardHeader $slide 'How GenAI contributed' '7'
    $rows = 6
    $columns = 3
    $tableShape = $slide.Shapes.AddTable($rows, $columns, 64, 118, 828, 336)
    $table = $tableShape.Table
    $values = @(
        @('Task', 'GenAI output', 'Review or correction'),
        @('GUI', 'Swing layouts and dialogs', 'Two-step booking; readable buttons under Windows theme'),
        @('Database', 'Schema, DAOs and embedded Derby setup', 'Prepared statements; transactions; schema bootstrap'),
        @('Patterns', 'DAO, Factory, Singleton and Observer', 'Kept only patterns with concrete call paths'),
        @('Tests', 'Ten JUnit 4 cases', 'Compiled and run through Maven'),
        @('Debugging', 'Initial overlap query', 'Regression test before the fix')
    )
    for ($row = 1; $row -le $rows; $row++) {
        $table.Rows.Item($row).Height = 56
        for ($column = 1; $column -le $columns; $column++) {
            $cell = $table.Cell($row, $column)
            $cell.Shape.TextFrame.TextRange.Text = $values[$row - 1][$column - 1]
            $cell.Shape.TextFrame.TextRange.Font.Name = 'Aptos'
            $cell.Shape.TextFrame.TextRange.Font.Size = if ($row -eq 1) { 14 } else { 13 }
            $cell.Shape.TextFrame.TextRange.Font.Bold = if ($row -eq 1) { -1 } else { 0 }
            $cell.Shape.TextFrame.TextRange.Font.Color.RGB = if ($row -eq 1) { $surface } else { $ink }
            $cell.Shape.TextFrame.TextRange.ParagraphFormat.Alignment = if ($column -eq 1) { 2 } else { 1 }
            $cell.Shape.Fill.ForeColor.RGB = if ($row -eq 1) { $navy } elseif ($row % 2 -eq 0) { (Color-Rgb 248 250 252) } else { $surface }
            $cell.Shape.TextFrame.VerticalAnchor = 3
        }
    }
    Add-Text $slide 'Git history preserves the failing test before the fix.' 64 478 800 24 15 $gold $true | Out-Null
    Add-Notes $slide '6:05-7:15. Summarize how AI drafting was checked against runnable evidence. Point to the wrong assumption, the failing test, the fix and the passing suite. End by explaining that Sections 1.2 and 2.2 were written separately by the student.'

    $presentation.SaveAs($outputPptx, 24)
    for ($index = 1; $index -le $presentation.Slides.Count; $index++) {
        $name = '{0:D2}_{1}.png' -f $index, @('title','extension','booking_workflow','architecture','tests','defect_fix','genai_review')[$index - 1]
        $presentation.Slides.Item($index).Export((Join-Path $slideDir $name), 'PNG', 1600, 900)
    }
    $presentation.Close()
} finally {
    $powerPoint.Quit()
    [System.Runtime.InteropServices.Marshal]::ReleaseComObject($powerPoint) | Out-Null
}

Write-Output $outputPptx
