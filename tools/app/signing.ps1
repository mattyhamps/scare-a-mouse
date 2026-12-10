# The iPhone app's signing, done by Matt on his own PC (docs/APP_STORE.md, "Step 2: the one-time setup"). The private key
# is made here and only ever goes into GitHub's secrets: nothing is printed, and nothing goes in the repository.
# The files are kept in a folder outside OneDrive (%USERPROFILE%\pipsqueak-signing), so they're never synced anywhere.
# Run each step from the repository's folder:
#   powershell -ExecutionPolicy Bypass -File tools\app\signing.ps1 request
#       makes the private key and the signing request (pipsqueak.csr) to upload to Apple
#   powershell -ExecutionPolicy Bypass -File tools\app\signing.ps1 environment [BRANCH]
#       makes GitHub's "app-store" environment: only main (and BRANCH, if given, for a first test) may use it, and
#       each run waits for your approval
#   powershell -ExecutionPolicy Bypass -File tools\app\signing.ps1 secrets CERTIFICATE.cer PROFILE.mobileprovision KEY.p8
#       turns Apple's certificate into a password-protected .p12 and puts everything into the environment's secrets;
#       it asks for the Team ID, the Key ID and the Issuer ID, and removes the old repository-wide secrets
#   powershell -ExecutionPolicy Bypass -File tools\app\signing.ps1 profile PROFILE.mobileprovision
#       replaces only the profile secret, after the profile was edited at Apple (a new capability, like Game Center)
# Each year, when the certificate and the profile expire: request, make both again at Apple, then secrets.
param([Parameter(Mandatory = $true)][ValidateSet('request', 'environment', 'secrets', 'profile')][string]$Step,
      [string]$A, [string]$B, [string]$C)
$ErrorActionPreference = 'Stop'
$repo = 'mattyhamps/scare-a-mouse'
$dir = Join-Path $env:USERPROFILE 'pipsqueak-signing'
$openssl = 'C:\Program Files\Git\usr\bin\openssl.exe'
if (-not (Test-Path $openssl)) { throw "openssl not found at $openssl (it comes with Git for Windows)" }
function Invoke-Ssl { & $openssl @args; if ($LASTEXITCODE) { throw "openssl $($args[0]) failed" } }
New-Item -ItemType Directory -Force $dir | Out-Null

if ($Step -eq 'request') {
  $key = Join-Path $dir 'pipsqueak.key'
  if (Test-Path $key) { throw "$key already exists. Move it away first if you really want a new key." }
  Invoke-Ssl genrsa -out $key 2048 2>$null
  Invoke-Ssl req -new -key $key -out (Join-Path $dir 'pipsqueak.csr') -subj '/CN=Pipsqueak Distribution/C=US'
  Write-Host "Made the key and the request. Upload this file to Apple: $(Join-Path $dir 'pipsqueak.csr')"
}

if ($Step -eq 'environment') {
  $me = gh api user --jq .id
  $body = @{ reviewers = @(@{ type = 'User'; id = [int]$me }); deployment_branch_policy = @{ protected_branches = $false; custom_branch_policies = $true } }
  $json = Join-Path $dir 'environment.json'
  $body | ConvertTo-Json -Depth 5 | Set-Content -Encoding ascii $json
  gh api -X PUT "repos/$repo/environments/app-store" --input $json | Out-Null
  Remove-Item $json
  $branches = @('main') + @($A | Where-Object { $_ })
  foreach ($br in $branches) { gh api -X POST "repos/$repo/environments/app-store/deployment-branch-policies" -f name=$br -f type=branch 2>$null | Out-Null }
  Write-Host "The app-store environment is ready: branches $($branches -join ', '), and each run waits for your approval."
}

if ($Step -eq 'secrets') {
  if (-not ($A -and $B -and $C)) { throw 'usage: signing.ps1 secrets CERTIFICATE.cer PROFILE.mobileprovision KEY.p8' }
  foreach ($f in $A, $B, $C) { if (-not (Test-Path $f)) { throw "Not found: $f" } }
  # the three IDs first, each checked, so nothing is set until every answer looks right
  function Read-Id($prompt, $pattern, $example) {
    while ($true) { $v = (Read-Host $prompt).Trim(); if ($v -match $pattern) { return $v }; Write-Host "That doesn't look right: it should look like $example. Try again." }
  }
  $team = Read-Id 'Team ID (developer.apple.com > Account > Membership details)' '^[A-Z0-9]{10}$' 'AB12CD34EF (10 letters and digits)'
  $keyFile = [IO.Path]::GetFileNameWithoutExtension($C) -replace '^AuthKey_', ''
  $keyId = Read-Id "Key ID of the App Manager API key (from its file name: $keyFile)" '^[A-Z0-9]{10}$' '10 letters and digits'
  $issuer = Read-Id 'Issuer ID (App Store Connect > Users and Access > Integrations, above the key list)' '^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$' '69a6de70-xxxx-xxxx-xxxx-xxxxxxxxxxxx'
  $key = Join-Path $dir 'pipsqueak.key'
  $pem = Join-Path $dir 'pipsqueak.pem'; $p12 = Join-Path $dir 'pipsqueak.p12'; $pw = Join-Path $dir 'p12-password.txt'
  Invoke-Ssl x509 -inform DER -in $A -out $pem
  # the certificate must belong to the key made by "request"
  if ((& $openssl x509 -noout -modulus -in $pem) -ne (& $openssl rsa -noout -modulus -in $key 2>$null)) { throw 'That certificate was not made from this PC''s signing request.' }
  -join ((1..32) | ForEach-Object { '{0:x}' -f (Get-Random -Maximum 16) }) | Set-Content -NoNewline -Encoding ascii $pw
  # the older encryption, because the Mac's keychain can't open OpenSSL 3's default
  Invoke-Ssl pkcs12 -export -inkey $key -in $pem -out $p12 -name 'Pipsqueak Distribution' -passout "file:$pw" `
    -keypbe PBE-SHA1-3DES -certpbe PBE-SHA1-3DES -macalg sha1
  $b64 = { param($f) [Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path $f))) }
  function Set-Secret($name, $value) { gh secret set $name --env app-store -R $repo --body $value; if ($LASTEXITCODE) { throw "couldn't set $name" } }
  Set-Secret SIGNING_P12 (& $b64 $p12)
  Set-Secret SIGNING_P12_PASSWORD (Get-Content -Raw $pw)
  Set-Secret SIGNING_PROFILE (& $b64 $B)
  Set-Secret ASC_KEY_P8 (Get-Content -Raw $C)
  Set-Secret APPLE_TEAM_ID $team
  Set-Secret ASC_KEY_ID $keyId
  Set-Secret ASC_ISSUER_ID $issuer
  # the old repository-wide copies: any workflow could read those
  foreach ($n in 'APPLE_TEAM_ID', 'ASC_KEY_ID', 'ASC_ISSUER_ID', 'ASC_KEY_P8') { gh secret delete $n -R $repo 2>$null | Out-Null }
  Write-Host "Done: seven secrets in the app-store environment. Keep $dir safe (a USB stick or a password manager); never put it in OneDrive or the repo."
}

if ($Step -eq 'profile') {
  if (-not $A -or -not (Test-Path $A)) { throw 'usage: signing.ps1 profile PROFILE.mobileprovision' }
  gh secret set SIGNING_PROFILE --env app-store -R $repo --body ([Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path $A))))
  if ($LASTEXITCODE) { throw "couldn't set SIGNING_PROFILE" }
  Write-Host 'Done: the new profile is in the app-store environment. The certificate and the other secrets are unchanged.'
}
