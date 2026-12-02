param(
    [string]$OutputPath = (Join-Path (Split-Path $PSScriptRoot -Parent) 'P79_26365689.zip')
)

$ErrorActionPreference = 'Stop'
$project = $PSScriptRoot
$report = Join-Path $project 'Assignment2_Report_Group79.docx'
$reportPdf = Join-Path $project 'Assignment2_Report_Group79.pdf'
$video = Join-Path $project 'video-assets\demo.mp4'

if (-not (Test-Path -LiteralPath $report -PathType Leaf)) {
    throw "Report not found: $report"
}
if (-not (Test-Path -LiteralPath $video -PathType Leaf)) {
    throw "Place your final recording at $video before packaging."
}

Add-Type -AssemblyName System.IO.Compression.FileSystem
$reportArchive = [System.IO.Compression.ZipFile]::OpenRead($report)
try {
    $documentEntry = $reportArchive.GetEntry('word/document.xml')
    $reader = New-Object System.IO.StreamReader($documentEntry.Open())
    try {
        $documentXml = $reader.ReadToEnd()
    } finally {
        $reader.Dispose()
    }
} finally {
    $reportArchive.Dispose()
}
if ($documentXml.Contains('STUDENT-AUTHORED SECTION')) {
    throw 'Sections 1.2 and 2.2 still contain student-authored placeholders. Complete them before packaging.'
}

if ((-not (Test-Path -LiteralPath $reportPdf -PathType Leaf)) -or
        ((Get-Item $report).LastWriteTimeUtc -gt (Get-Item $reportPdf).LastWriteTimeUtc)) {
    $word = New-Object -ComObject Word.Application
    try {
        $word.Visible = $false
        $word.DisplayAlerts = 0
        $document = $word.Documents.Open($report, $false, $true)
        try {
            $document.ExportAsFixedFormat($reportPdf, 17, $false, 0, 0, 0, 0, 0,
                $true, $true, 0, $true, $true, $false)
        } finally {
            $document.Close(0)
        }
    } finally {
        $word.Quit()
    }
}

if (Test-Path -LiteralPath $OutputPath) {
    Remove-Item -LiteralPath $OutputPath -Force
}

$outputDirectory = Split-Path -Parent $OutputPath
New-Item -ItemType Directory -Path $outputDirectory -Force | Out-Null
$archive = [System.IO.Compression.ZipFile]::Open(
    $OutputPath,
    [System.IO.Compression.ZipArchiveMode]::Create)
try {
    $excludedDirectories = @(
        (Join-Path $project 'target'),
        (Join-Path $project 'data'),
        (Join-Path $project 'report-assets\tmp'),
        (Join-Path $project 'report-assets\rendered')
    )
    $files = Get-ChildItem -LiteralPath $project -Recurse -Force -File | Where-Object {
        $file = $_
        -not ($excludedDirectories | Where-Object {
            $file.FullName.StartsWith($_, [System.StringComparison]::OrdinalIgnoreCase)
        })
    }
    foreach ($file in $files) {
        $relative = $file.FullName.Substring($project.Length).TrimStart('\', '/')
        $entryName = 'HotelBookingSystem/' + ($relative -replace '\\', '/')
        [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile(
            $archive, $file.FullName, $entryName,
            [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }
} finally {
    $archive.Dispose()
}

Write-Output $OutputPath
