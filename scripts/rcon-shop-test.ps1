$ErrorActionPreference = 'Stop'

$client = [System.Net.Sockets.TcpClient]::new('127.0.0.1', 25575)
$stream = $client.GetStream()
$encoding = [System.Text.Encoding]::UTF8

function Send-RconPacket([int]$RequestId, [int]$Type, [string]$Body) {
    $bodyBytes = $encoding.GetBytes($Body)
    $length = 4 + 4 + $bodyBytes.Length + 2
    $buffer = New-Object byte[] (4 + $length)
    [BitConverter]::GetBytes($length).CopyTo($buffer, 0)
    [BitConverter]::GetBytes($RequestId).CopyTo($buffer, 4)
    [BitConverter]::GetBytes($Type).CopyTo($buffer, 8)
    $bodyBytes.CopyTo($buffer, 12)
    $stream.Write($buffer, 0, $buffer.Length)
}

function Read-Exact([int]$Count) {
    $buffer = New-Object byte[] $Count
    $offset = 0
    while ($offset -lt $Count) {
        $read = $stream.Read($buffer, $offset, $Count - $offset)
        if ($read -le 0) {
            throw 'RCON connection closed'
        }
        $offset += $read
    }
    return $buffer
}

function Read-RconPacket {
    $lenBytes = Read-Exact 4
    $length = [BitConverter]::ToInt32($lenBytes, 0)
    $data = Read-Exact $length
    $bodyLength = [Math]::Max(0, $length - 10)
    [pscustomobject]@{
        RequestId = [BitConverter]::ToInt32($data, 0)
        Type = [BitConverter]::ToInt32($data, 4)
        Body = $encoding.GetString($data, 8, $bodyLength).Trim()
    }
}

function Invoke-Rcon([int]$Id, [string]$Command) {
    Send-RconPacket $Id 2 $Command
    Read-RconPacket
}

try {
    Send-RconPacket 1 3 'pokeeconomy-test'
    $auth = Read-RconPacket
    if ($auth.RequestId -eq -1) {
        throw 'RCON auth failed'
    }

    $commands = @(
        'list',
        'clear RegulusXV minecraft:apple 64',
        'eco set RegulusXV 100',
        'execute as RegulusXV run shop list',
        'execute as RegulusXV run shop buy apple 2',
        'execute as RegulusXV run bal',
        'clear RegulusXV minecraft:apple 0',
        'execute as RegulusXV run shop sell apple 1',
        'execute as RegulusXV run bal',
        'execute as RegulusXV run shop sell apple 64',
        'eco set RegulusXV 0',
        'execute as RegulusXV run shop buy bread 1',
        'baltop'
    )

    $id = 2
    foreach ($command in $commands) {
        $response = Invoke-Rcon $id $command
        "> $command"
        if ([string]::IsNullOrWhiteSpace($response.Body)) {
            '(sem resposta)'
        } else {
            $response.Body
        }
        $id++
    }
} finally {
    $client.Close()
}
