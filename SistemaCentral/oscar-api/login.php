<?php

require_once __DIR__ . '/config.php';
require_once __DIR__ . '/token.php';

exigirMetodo('POST');
$dados = lerJson();

$login = textoObrigatorio($dados, 'login', 50);
$senha = textoObrigatorio($dados, 'senha', 100);

$pdo = conectar();

$stmt = $pdo->prepare('SELECT id, nome, senha_hash FROM usuario WHERE login = ?');
$stmt->execute([$login]);
$usuario = $stmt->fetch();

if (!$usuario || !hash_equals($usuario['senha_hash'], hash('sha256', $senha))) {
    erro(401, 'Login ou senha incorretos.');
}

$usuarioId = (int)$usuario['id'];

$token = gerarToken($pdo, $usuarioId);

$stmt = $pdo->prepare(
    'SELECT f.nome AS filme, d.nome AS diretor
       FROM voto v
       JOIN filme f ON f.id = v.filme_id
       JOIN diretor d ON d.id = v.diretor_id
      WHERE v.usuario_id = ?'
);
$stmt->execute([$usuarioId]);
$voto = $stmt->fetch();

responder(200, [
    'sucesso'       => true,
    'mensagem'      => 'Login realizado com sucesso.',
    'usuarioId'     => $usuarioId,
    'nome'          => $usuario['nome'],
    'token'         => $token,
    'jaVotou'       => (bool)$voto,
    'filmeVotado'   => $voto ? $voto['filme'] : null,
    'diretorVotado' => $voto ? $voto['diretor'] : null,
]);
