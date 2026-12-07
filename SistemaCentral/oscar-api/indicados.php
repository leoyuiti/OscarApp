<?php

require_once __DIR__ . '/config.php';

function lerListaJson(string $url, string $arquivoLocal): ?array
{
    $contexto = stream_context_create(['http' => ['timeout' => 5]]);
    $conteudo = @file_get_contents($url, false, $contexto);
    if ($conteudo === false) {
        $conteudo = @file_get_contents($arquivoLocal);
    }
    if ($conteudo === false) {
        return null;
    }
    $lista = json_decode($conteudo, true);
    return is_array($lista) ? $lista : null;
}

function sincronizarIndicados(PDO $pdo): ?array
{
    $filmes = lerListaJson(URL_FILMES, __DIR__ . '/filme.json');
    $diretores = lerListaJson(URL_DIRETORES, __DIR__ . '/diretor.json');
    if ($filmes === null || $diretores === null) {
        return null;
    }

    $idsFilmes = [];
    $idsDiretores = [];

    $pdo->beginTransaction();

    $stmtFilme = $pdo->prepare(
        'INSERT INTO filme (id, nome, genero, foto) VALUES (?, ?, ?, ?)
         ON DUPLICATE KEY UPDATE nome = VALUES(nome), genero = VALUES(genero), foto = VALUES(foto)'
    );
    foreach ($filmes as $filme) {
        if (!isset($filme['id'], $filme['nome'])) {
            continue;
        }
        $id = (string)$filme['id'];
        $stmtFilme->execute([$id, $filme['nome'], $filme['genero'] ?? null, $filme['foto'] ?? null]);
        $idsFilmes[] = $id;
    }

    $stmtDiretor = $pdo->prepare(
        'INSERT INTO diretor (id, nome) VALUES (?, ?) ON DUPLICATE KEY UPDATE nome = VALUES(nome)'
    );
    foreach ($diretores as $diretor) {
        if (!isset($diretor['id'], $diretor['nome'])) {
            continue;
        }
        $id = (string)$diretor['id'];
        $stmtDiretor->execute([$id, $diretor['nome']]);
        $idsDiretores[] = $id;
    }

    $pdo->commit();

    return ['filmes' => $idsFilmes, 'diretores' => $idsDiretores];
}

function existeNoBanco(PDO $pdo, string $tabela, string $id): bool
{
    $stmt = $pdo->prepare("SELECT 1 FROM $tabela WHERE id = ?");
    $stmt->execute([$id]);
    return (bool)$stmt->fetch();
}

if (basename($_SERVER['SCRIPT_FILENAME']) === basename(__FILE__)) {
    exigirMetodo('POST');
    $resultado = sincronizarIndicados(conectar());
    if ($resultado === null) {
        erro(502, 'Não foi possível ler os JSONs de filmes e diretores.');
    }
    responder(200, [
        'sucesso'   => true,
        'mensagem'  => 'Filmes e diretores carregados no banco.',
        'filmes'    => count($resultado['filmes']),
        'diretores' => count($resultado['diretores']),
    ]);
}
