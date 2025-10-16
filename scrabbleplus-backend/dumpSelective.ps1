# dumpSelective.ps1
[CmdletBinding()]
param(
    [string]$OutFile = "spring-dump.txt",
    [int]$HeadLines = 0,
    [int]$TailLines = 0,
    [ValidateSet('folders','files','both')]
    [string]$SelectMode = 'folders',
    [switch]$NoInteractive
)

$ErrorActionPreference = 'Stop'
$root = (Get-Location).Path
$excludeRe = '(\\|/)(?:\.git|target|build|out|node_modules|bin|obj|\.idea|\.vscode)(?:\\|/|$)'
$exts = @('java','xml','yml','yaml')

function Get-Lang($path) {
    $ext = [IO.Path]::GetExtension($path).TrimStart('.').ToLowerInvariant()
    switch ($ext) { 'java' { 'java' } 'xml' { 'xml' } 'yml' { 'yaml' } 'yaml' { 'yaml' } default { '' } }
}
function Get-RelPath($base, $target) {
    try {
        $uri1 = New-Object System.Uri($base + [IO.Path]::DirectorySeparatorChar)
        $uri2 = New-Object System.Uri($target)
        ($uri1.MakeRelativeUri($uri2).ToString() -replace '/', '\')
    } catch { $target }
}
function Select-WithOutGridView {
    param([object[]]$InputObjects,[string]$Title='Select items')
    $ogv = Get-Command Out-GridView -ErrorAction SilentlyContinue
    if (-not $ogv) { return $null }
    try { $InputObjects | Out-GridView -Title $Title -PassThru } catch { $null }
}
function Select-FoldersWinForms {
    Add-Type -AssemblyName System.Windows.Forms | Out-Null
    $picked = New-Object System.Collections.Generic.List[string]
    while ($true) {
        $dlg = New-Object System.Windows.Forms.FolderBrowserDialog
        $dlg.Description = "Pick a folder (Cancel to stop)"
        $dlg.SelectedPath = $root
        if ($dlg.ShowDialog() -ne [System.Windows.Forms.DialogResult]::OK) { break }
        if ($dlg.SelectedPath -and -not ($picked -contains $dlg.SelectedPath)) { $picked.Add($dlg.SelectedPath) }
        $choices = [System.Management.Automation.Host.ChoiceDescription[]]@(
            (New-Object System.Management.Automation.Host.ChoiceDescription "&Add another"),
            (New-Object System.Management.Automation.Host.ChoiceDescription "&Done")
        )
        $ans = $host.UI.PromptForChoice("Add more?", "Add another folder?", $choices, 1)
        if ($ans -ne 0) { break }
    }
    $picked
}
function Select-FoldersInteractive {
    param([string]$ExcludeRe)
    $dirs = Get-ChildItem -Directory -Recurse | Where-Object { $_.FullName -notmatch $ExcludeRe }
    if (-not $dirs) { return @() }
    $rows = $dirs | ForEach-Object { [pscustomobject]@{ Name=$_.Name; Path=$_.FullName; Relative=(Get-RelPath $root $_.FullName) } }
    $sel = Select-WithOutGridView -InputObjects $rows -Title "Select folders (multi-select)"
    if ($sel) { return $sel.Path }
    $wf = Select-FoldersWinForms
    if ($wf) { return $wf }
    Write-Host "Enter folder indexes (comma-separated):" -ForegroundColor Yellow
    $i=0; $rows | Select-Object @{n='#';e={ '{0,3}' -f (++$script:i)}}, Relative | Format-Table -AutoSize
    $idxs = (Read-Host "Indexes") -split '[,\s]+' | Where-Object { $_ -match '^\d+$' } | ForEach-Object {[int]$_}
    $rows[$idxs - 1].Path
}
function Select-FilesInteractive {
    param([string]$ExcludeRe,[string[]]$Extensions)
    $extRe = '^\.(' + ($Extensions -join '|') + ')$'
    $files = Get-ChildItem -Recurse -File | Where-Object { $_.FullName -notmatch $ExcludeRe -and $_.Extension -match $extRe }
    if (-not $files) { return @() }
    $rows = $files | ForEach-Object {
        [pscustomobject]@{
            Relative = Get-RelPath $root $_.FullName
            SizeKB   = [math]::Round($_.Length/1KB,1)
            Path     = $_.FullName
            Ext      = $_.Extension.TrimStart('.').ToLower()
        }
    }
    $sel = Select-WithOutGridView -InputObjects $rows -Title "Select files (multi-select)"
    if ($sel) { return $sel.Path }
    Write-Host "Enter file indexes (comma-separated):" -ForegroundColor Yellow
    $i=0; $rows | Select-Object @{n='#';e={ '{0,4}' -f (++$script:i)}}, Ext, SizeKB, Relative | Format-Table -AutoSize
    $idxs = (Read-Host "Indexes") -split '[,\s]+' | Where-Object { $_ -match '^\d+$' } | ForEach-Object {[int]$_}
    $rows[$idxs - 1].Path
}

# Git info (optional)
$gitInfo = $null
try {
    $branch = (git rev-parse --abbrev-ref HEAD 2>$null)
    if ($branch) {
        $commit = (git rev-parse --short HEAD 2>$null)
        git diff --quiet --ignore-submodules HEAD 2>$null
        $dirty = if ($LASTEXITCODE -ne 0) { '*dirty*' } else { 'clean' }
        $gitInfo = @{ Branch=$branch.Trim(); Commit=$commit.Trim(); Status=$dirty }
    }
} catch {}

"### Spring Project Source Dump" | Out-File $OutFile -Encoding UTF8
"Root: $root" | Out-File $OutFile -Append -Encoding UTF8
"Generated: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')" | Out-File $OutFile -Append -Encoding UTF8
if ($gitInfo) { "Git: branch=$($gitInfo.Branch), commit=$($gitInfo.Commit), status=$($gitInfo.Status)" | Out-File $OutFile -Append -Encoding UTF8 }
"`n---`n" | Out-File $OutFile -Append -Encoding UTF8

# Build selection
$selectedFiles = @()

if ($NoInteractive) {
    $selectedFiles = Get-ChildItem -Recurse -File | Where-Object {
        $_.FullName -notmatch $excludeRe -and $_.Extension.TrimStart('.') -in $exts
    } | Select-Object -ExpandProperty FullName
} else {
    switch ($SelectMode) {
        'folders' {
            $pickedDirs = Select-FoldersInteractive -ExcludeRe $excludeRe
            if (-not $pickedDirs -or $pickedDirs.Count -eq 0) { Write-Host "No folders selected. Exiting."; return }
            foreach ($d in $pickedDirs) {
                $selectedFiles += Get-ChildItem -Recurse -File -Path $d | Where-Object {
                    $_.FullName -notmatch $excludeRe -and $_.Extension.TrimStart('.') -in $exts
                } | Select-Object -ExpandProperty FullName
            }
        }
        'files' {
            $selectedFiles = Select-FilesInteractive -ExcludeRe $excludeRe -Extensions $exts
            if (-not $selectedFiles -or $selectedFiles.Count -eq 0) { Write-Host "No files selected. Exiting."; return }
        }
        'both' {
            $pickedDirs  = Select-FoldersInteractive -ExcludeRe $excludeRe
            $pickedFiles = Select-FilesInteractive -ExcludeRe $excludeRe -Extensions $exts
            $selectedFiles = @()
            if ($pickedFiles) { $selectedFiles += $pickedFiles }
            if ($pickedDirs) {
                foreach ($d in $pickedDirs) {
                    $selectedFiles += Get-ChildItem -Recurse -File -Path $d | Where-Object {
                        $_.FullName -notmatch $excludeRe -and $_.Extension.TrimStart('.') -in $exts
                    } | Select-Object -ExpandProperty FullName
                }
            }
            if (-not $selectedFiles -or $selectedFiles.Count -eq 0) { Write-Host "Nothing selected. Exiting."; return }
            $selectedFiles = $selectedFiles | Select-Object -Unique
        }
    }
}

$selectedFiles = $selectedFiles | Sort-Object
$dumpCount = 0

foreach ($fullPath in $selectedFiles) {
    $f = Get-Item -LiteralPath $fullPath
    $rel = Get-RelPath $root $f.FullName
    $lang = Get-Lang $f.FullName

    "==== BEGIN FILE: $rel" | Out-File $OutFile -Append -Encoding UTF8
    "Size: $($f.Length) bytes" | Out-File $OutFile -Append -Encoding UTF8
    if ($gitInfo) { "GitRef: $($gitInfo.Branch)@$($gitInfo.Commit)" | Out-File $OutFile -Append -Encoding UTF8 }
    "" | Out-File $OutFile -Append -Encoding UTF8

    try {
        $text = Get-Content -Raw -Encoding UTF8 -LiteralPath $f.FullName
        if ($HeadLines -gt 0 -and $TailLines -ge 0) {
            $lines = $text -split "`r?`n"
            if ($lines.Count -gt ($HeadLines + $TailLines) -and $TailLines -gt 0) {
                $head = $lines[0..([Math]::Min($HeadLines, $lines.Count-1))]
                $tail = $lines[($lines.Count - $TailLines)..($lines.Count - 1)]
                $text = ($head -join "`n") + "`n... [truncated] ...`n" + ($tail -join "`n")
            } elseif ($lines.Count -gt $HeadLines -and $TailLines -eq 0) {
                $head = $lines[0..([Math]::Min($HeadLines, $lines.Count-1))]
                $text = ($head -join "`n") + "`n... [truncated] ..."
            }
        }
        ('```{0}' -f $lang) | Out-File $OutFile -Append -Encoding UTF8
        $text | Out-File $OutFile -Append -Encoding UTF8
        '```' | Out-File $OutFile -Append -Encoding UTF8
    } catch {
        '```' | Out-File $OutFile -Append -Encoding UTF8
        "!! Failed to read file: $($_.Exception.Message)" | Out-File $OutFile -Append -Encoding UTF8
        '```' | Out-File $OutFile -Append -Encoding UTF8
    }

    "`n==== END FILE`n`n" | Out-File $OutFile -Append -Encoding UTF8
    $dumpCount++
}

"---`n### End of Dump" | Out-File $OutFile -Append -Encoding UTF8
Write-Host "Wrote $dumpCount files to $OutFile"
