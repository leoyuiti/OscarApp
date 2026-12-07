package com.trabalho.oscarapp.dao

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.trabalho.oscarapp.db.DBHelper
import com.trabalho.oscarapp.model.Diretor
import com.trabalho.oscarapp.model.Filme
import com.trabalho.oscarapp.model.VotoLocal

class VotoDAO(private val context: Context) {
    private val dbHelper = DBHelper(context)

    fun getVoto(usuarioId: Int): VotoLocal? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DBHelper.TABLE_NAME, null, "usuario_id=?",
            arrayOf(usuarioId.toString()), null, null, null
        )
        var voto: VotoLocal? = null
        if (cursor.moveToFirst()) {
            voto = VotoLocal(
                usuarioId = usuarioId,
                filmeId = cursor.getString(cursor.getColumnIndexOrThrow("filme_id")),
                filmeNome = cursor.getString(cursor.getColumnIndexOrThrow("filme_nome")),
                diretorId = cursor.getString(cursor.getColumnIndexOrThrow("diretor_id")),
                diretorNome = cursor.getString(cursor.getColumnIndexOrThrow("diretor_nome")),
                confirmado = cursor.getInt(cursor.getColumnIndexOrThrow("confirmado")) == 1
            )
        }
        cursor.close()
        db.close()
        return voto
    }

    fun salvarFilme(usuarioId: Int, filme: Filme) {
        val values = ContentValues().apply {
            put("filme_id", filme.id)
            put("filme_nome", filme.nome)
        }
        salvar(usuarioId, values)
    }

    fun salvarDiretor(usuarioId: Int, diretor: Diretor) {
        val values = ContentValues().apply {
            put("diretor_id", diretor.id)
            put("diretor_nome", diretor.nome)
        }
        salvar(usuarioId, values)
    }

    fun marcarConfirmado(usuarioId: Int, filmeNome: String? = null, diretorNome: String? = null) {
        val values = ContentValues().apply {
            put("confirmado", 1)
            if (filmeNome != null) put("filme_nome", filmeNome)
            if (diretorNome != null) put("diretor_nome", diretorNome)
        }
        salvar(usuarioId, values)
    }

    private fun salvar(usuarioId: Int, values: ContentValues) {
        val db = dbHelper.writableDatabase
        val linhas = db.update(DBHelper.TABLE_NAME, values, "usuario_id=?", arrayOf(usuarioId.toString()))
        if (linhas == 0) {
            values.put("usuario_id", usuarioId)
            db.insertWithOnConflict(DBHelper.TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        }
        db.close()
    }
}
