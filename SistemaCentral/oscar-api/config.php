<?php

define('DB_HOST', 'localhost');
define('DB_NOME', 'oscar');
define('DB_USUARIO', 'root');
define('DB_SENHA', '');

define('URL_FILMES', 'http://200.236.3.97/filme.json');
define('URL_DIRETORES', 'http://200.236.3.97/diretor.json');

header('Content-Type: application/json; charset=utf-8');

function responder(int $codigoHttp, array $dados): void
{
    http_response_code($codigoHttp);
    echo json_encode($dados, JSON_UNESCAPED_UNICODE);
    exit;
}

function erro(int $codigoHttp, string $mensagem): void
{
    responder($codigoHttp, ['sucesso' => false, 'mensagem' => $mensagem]);
}

function exigirMetodo(string $metodo): void
{
    if ($_SERVER['REQUEST_METHOD'] !== $metodo) {
        header('Allow: ' . $metodo);
        erro(405, "Método não permitido. Use $metodo.");
    }
}

function lerJson(): array
{
    $dados = json_decode(file_get_contents('php://input'), true);
    if (!is_array($dados)) {
        erro(400, 'Corpo da requisição deve ser um JSON válido.');
    }
    return $dados;
}

function textoObrigatorio(array $dados, string $campo, int $tamanhoMax = 100): string
{
    $valor = isset($dados[$campo]) && is_scalar($dados[$campo]) ? trim((string)$dados[$campo]) : '';
    if ($valor === '') {
        erro(400, "O campo '$campo' é obrigatório.");
    }
    if (mb_strlen($valor) > $tamanhoMax) {
        erro(400, "O campo '$campo' deve ter no máximo $tamanhoMax caracteres.");
    }
    return $valor;
}

function inteiroObrigatorio(array $dados, string $campo, int $min, int $max): int
{
    if (!isset($dados[$campo]) || filter_var($dados[$campo], FILTER_VALIDATE_INT) === false) {
        erro(400, "O campo '$campo' deve ser um número inteiro.");
    }
    $valor = (int)$dados[$campo];
    if ($valor < $min || $valor > $max) {
        erro(400, "O campo '$campo' deve estar entre $min e $max.");
    }
    return $valor;
}

function conectar(): PDO
{
    try {
        return new PDO(
            'mysql:host=' . DB_HOST . ';dbname=' . DB_NOME . ';charset=utf8mb4',
            DB_USUARIO,
            DB_SENHA,
            [
                PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
                PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            ]
        );
    } catch (PDOException $e) {
        erro(500, 'Erro ao conectar ao banco de dados.');
    }
}
