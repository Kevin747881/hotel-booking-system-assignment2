$ErrorActionPreference = 'Stop'

$output = Join-Path $PSScriptRoot 'own-recording-edit\narration'
New-Item -ItemType Directory -Path $output -Force | Out-Null

$narration = [ordered]@{
    '01' = 'This is the Hotel Booking System for Assignment Two. The project uses Java Swing, Apache Derby Embedded and JUnit Four.'
    '02' = 'Gen AI helped map requirements, draft the Swing interface, design the database layer and propose tests. I reviewed the workflow, ran the application and checked the evidence.'
    '03' = 'Three prompts shaped the implementation: design the Swing workflow and service layers; use Derby through DAO interfaces; and create JUnit Four tests for database and booking rules.'
    '04' = 'The build completed successfully with ten tests, zero failures and zero errors.'
    '05' = 'After sign in, the dashboard shows occupancy, active bookings, revenue and room inventory.'
    '06' = 'The booking workflow starts with the guest, then evaluates the requested dates and available rooms.'
    '07' = 'Check in changes the reservation status. Check out creates an invoice and releases the room.'
    '08' = 'The architecture separates Swing views, application services, DAO contracts, JDBC implementations and Derby infrastructure.'
    '09' = 'The first generated overlap query missed a late portion conflict. A regression test exposed the problem, and the corrected half open interval now rejects real overlap while allowing adjacent stays.'
    '10' = 'Derby keeps guests, reservations and invoices in the embedded database, so the data remains after restart.'
    '11' = 'This recording demonstrates the GUI, database persistence, architecture, tests and an AI generated defect that was corrected.'
}

Add-Type -AssemblyName System.Speech
$speaker = New-Object System.Speech.Synthesis.SpeechSynthesizer
try {
    $speaker.SelectVoice('Microsoft Zira Desktop')
    $speaker.Rate = 0
    $speaker.Volume = 100
    $format = New-Object System.Speech.AudioFormat.SpeechAudioFormatInfo(
        48000,
        [System.Speech.AudioFormat.AudioBitsPerSample]::Sixteen,
        [System.Speech.AudioFormat.AudioChannel]::Mono)

    foreach ($entry in $narration.GetEnumerator()) {
        $path = Join-Path $output ("{0}.wav" -f $entry.Key)
        $speaker.SetOutputToWaveFile($path, $format)
        $speaker.Speak($entry.Value)
    }
} finally {
    $speaker.Dispose()
}

$narration.GetEnumerator() | ForEach-Object {
    [pscustomobject]@{
        Image = $_.Key
        Narration = $_.Value
    }
} | Export-Csv -Path (Join-Path $output 'narration.csv') -NoTypeInformation -Encoding UTF8

Write-Output $output
