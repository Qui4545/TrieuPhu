package com.quyln.trieuphu.db.entites

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
class Question(
    @field:ColumnInfo(name = "_id") @field:PrimaryKey var id: String, @field:ColumnInfo(
        name = "question"
    ) var question: String?, @field:ColumnInfo(name = "level") var level: Int, @field:ColumnInfo(
        name = "casea"
    ) var caseA: String?, @field:ColumnInfo(name = "caseb") var caseB: String?, @field:ColumnInfo(
        name = "casec"
    ) var caseC: String?, @field:ColumnInfo(name = "cased") var caseD: String?, @JvmField @field:ColumnInfo(
        name = "truecase"
    ) var trueCase: String?
) {
    override fun toString(): String {
        return "Question{" +
                "id='" + id + '\'' +
                ", question='" + question + '\'' +
                ", level=" + level +
                ", caseA='" + caseA + '\'' +
                ", caseB='" + caseB + '\'' +
                ", caseC='" + caseC + '\'' +
                ", caseD='" + caseD + '\'' +
                ", trueCase='" + trueCase + '\'' +
                '}'
    }
}
