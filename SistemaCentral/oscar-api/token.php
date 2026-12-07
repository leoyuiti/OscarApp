<?php

require_once __DIR__ . '/config.php';

function gerarToken(PDO $pdo, int $usuarioId): int
{
    $token = random_int(0, 100);

    $pdo->beginTransaction();

    $pdo->prepare('UPDATE sessao SET ativa = 0 WHERE usuario_id = ? AND ativa = 1')
        ->execute([$usuarioId]);
    $pdo->prepare('INSERT INTO sessao (usuario_id, token, ativa) VALUES (?, ?, 1)')
        ->execute([$usuarioId, $token]);
    $pdo->commit();

    return $token;
}

function sessaoAtiva(PDO $pdo, int $usuarioId): ?array
{
    $stmt = $pdo->prepare(
        'SELECT id, token FROM sessao WHERE usuario_id = ? AND ativa = 1 ORDER BY id DESC LIMIT 1'
    );
    $stmt->execute([$usuarioId]);
    $sessao = $stmt->fetch();
    return $sessao ?: null;
}

if (basename($_SERVER['SCRIPT_FILENAME']) === basename(__FILE__)) {
    erro(404, 'Use o serviço login.php para obter um token.');
}
