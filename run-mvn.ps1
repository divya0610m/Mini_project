param (
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$MavenArgs
)

$rootDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$env:JAVA_HOME = "$rootDir\tools\jdk-17.0.12+7"
$mvnCmd = "$rootDir\tools\apache-maven-3.9.6\bin\mvn.cmd"

& $mvnCmd @MavenArgs
