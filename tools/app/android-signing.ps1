# The Android app's upload key, made once by Matt on his own PC (docs/APP_STORE.md, "Android: the upload key"). From the
# repository's folder:
#   powershell -ExecutionPolicy Bypass -File tools\app\android-signing.ps1
# It makes the key and its password in %USERPROFILE%\pipsqueak-signing (the folder the iPhone's signing uses, outside
# OneDrive), and puts both into the secrets of GitHub's "app-store" environment, which only main may use and which waits
# for your approval. Nothing is printed, and nothing goes in the repository. Run it again and it keeps the same key and
# only sets the secrets again: it never replaces a key.
#
# Why this key must never be lost, or shared: Google Play takes an update only if it's signed with this key. That's how
# it knows the update comes from you and not from someone pretending to be you.
#   - Lost: you can't send updates until Google swaps it for a new one (you ask in Play Console, and it takes days).
#     Players keep their game, because the key on their phones is a different one that Google keeps (Play App Signing).
#   - Shared: whoever has it is one step closer to putting out an app as you. They'd still need your Play account too.
# So copy the two files onto a USB stick or into a password manager once it's made.
$ErrorActionPreference = 'Stop'
$repo = 'mattyhamps/scare-a-mouse'
$dir = Join-Path $env:USERPROFILE 'pipsqueak-signing'
$key = Join-Path $dir 'pipsqueak-upload.p12'
$pw = Join-Path $dir 'pipsqueak-upload-password.txt'

$keytool = $null
if ($env:JAVA_HOME) { $keytool = Join-Path $env:JAVA_HOME 'bin\keytool.exe' }
if (-not $keytool -or -not (Test-Path $keytool)) { $keytool = (Get-Command keytool -ErrorAction SilentlyContinue).Source }
if (-not $keytool) { throw 'keytool not found: it comes with Java 21, which builds the game. Check that JAVA_HOME is set.' }
gh api "repos/$repo/environments/app-store" --silent
if ($LASTEXITCODE) { throw 'GitHub''s app-store environment was not found. Is gh signed in (gh auth login)?' }

New-Item -ItemType Directory -Force $dir | Out-Null
if ((Test-Path $key) -and -not (Test-Path $pw)) { throw "$key is there but its password file isn't ($pw). Bring the password back from your copy." }
if (Test-Path $key) { Write-Host 'The upload key is already there: keeping it, and setting the secrets again.' }
else {
  $bytes = New-Object byte[] 24
  [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
  -join ($bytes | ForEach-Object { '{0:x2}' -f $_ }) | Set-Content -NoNewline -Encoding ascii $pw
  # Google asks for a key that lasts past 2033: this one lasts 50 years
  & $keytool -genkeypair -alias upload -keyalg RSA -keysize 4096 -validity 18250 -dname 'CN=Pipsqueak Upload, C=US' `
    -storetype PKCS12 -keystore $key -storepass:file $pw
  if ($LASTEXITCODE -or -not (Test-Path $key)) { Remove-Item $pw; throw 'keytool could not make the key' }
}
& $keytool -list -alias upload -keystore $key -storepass:file $pw | Out-Null
if ($LASTEXITCODE) { throw "The password in $pw doesn't open $key" }

function Set-Secret($name, $value) { gh secret set $name --env app-store -R $repo --body $value; if ($LASTEXITCODE) { throw "couldn't set $name" } }
Set-Secret ANDROID_UPLOAD_KEY ([Convert]::ToBase64String([IO.File]::ReadAllBytes($key)))
Set-Secret ANDROID_UPLOAD_PASSWORD (Get-Content -Raw $pw)
Write-Host ''
Write-Host 'Done: two secrets in the app-store environment. Now copy these two files onto a USB stick or into a password'
Write-Host 'manager, never into OneDrive, the repo or a chat:'
Write-Host "  $key"
Write-Host "  $pw"
