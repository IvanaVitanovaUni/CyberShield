$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$version = '12.6.1'
$base = 'https://repo.maven.apache.org/maven2/com/microsoft/sqlserver'
New-Item -ItemType Directory -Force lib | Out-Null
$arch = (cmd.exe /c "java -XshowSettings:properties -version 2>&1" | Out-String)
if ($arch -match 'os.arch\s*=\s*(amd64|x86_64)') { $cpu = 'x64' } elseif ($arch -match 'os.arch\s*=\s*(x86|i386)') { $cpu = 'x86' } else { throw 'Unsupported Java architecture. Use x64 JDK 17.' }
$jar = "mssql-jdbc-$version.jre11.jar"
$dll = "mssql-jdbc_auth-$version.$cpu.dll"
Invoke-WebRequest -UseBasicParsing "$base/mssql-jdbc/$version.jre11/$jar" -OutFile "lib/$jar"
Invoke-WebRequest -UseBasicParsing "$base/mssql-jdbc_auth/$version.$cpu/$dll" -OutFile "lib/$dll"
Write-Host 'JDBC ready. Run start.cmd.'
