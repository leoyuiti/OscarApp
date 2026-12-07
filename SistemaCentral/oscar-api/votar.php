<?php

require_once __DIR__ . '/config.php';
require_once __DIR__ . '/token.php';
require_once __DIR__ . '/indicados.php';

exigirMetodo('POST');
$dados = lerJson();

$usuarioId   = inteiroObrigatorio($dados, 'usuarioId', 1, PHP_INT_MAX);
$token       = inteiroObrigatorio($dados, 'token', 0, 100);
$filmeId     = textoObrigatorio($dados, 'filmeId', 20);
$filmeNome   = textoObrigatorio($dados, 'filmeNome', 150);
$diretorId   = textoObrigatorio($dados, 'diretorId', 20);
$diretorNome = textoObrigatorio($dados, 'diretorNome', 150);

$pdo = conectar();

$sessao = sessaoAtiva($pdo, $usuarioId);
if ($sessao === null || (int)$sessao['token'] !== $token) {
    erro(401, 'Token inválido. Confira o token exibido na tela de boas-vindas.');
}

$stmt = $pdo->prepare('SELECT 1 FROM voto WHERE usuario_id = ?');
$stmt->execute([$usuarioId]);
if ($stmt->fetch()) {
    erro(409, 'Este usuário já votou. Os votos não podem ser alterados.');
}

$indicados = sincronizarIndicados($pdo);

$filmeValido = $indicados !== null
    ? in_array($filmeId, $indicados['filmes'], true)
    : existeNoBanco($pdo, 'filme', $filmeId);
if (!$filmeValido) {
    erro(400, 'O filme escolhido não está entre os indicados.');
}

$diretorValido = $indicados !== null
    ? in_array($diretorId, $indicados['diretores'], true)
    : existeNoBanco($pdo, 'diretor', $diretorId);
if (!$diretorValido) {
    erro(400, 'O diretor escolhido não está entre os indicados.');
}

try {
    $pdo->prepare('INSERT INTO voto (usuario_id, filme_id, diretor_id, sessao_id) VALUES (?, ?, ?, ?)')
        ->execute([$usuarioId, $filmeId, $diretorId, (int)$sessao['id']]);
} catch (PDOException $e) {
    if ($e->getCode() === '23000') {
        erro(409, 'Este usuário já votou. Os votos não podem ser alterados.');
    }
    erro(500, 'Erro ao registrar o voto.');
}

responder(200, [
    'sucesso'  => true,
    'mensagem' => "Votos registrados com sucesso: $filmeNome e $diretorNome. Obrigado por votar!",
]);
