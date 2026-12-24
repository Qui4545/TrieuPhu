package com.quyln.trieuphu.db.dao

import androidx.room.Dao
import androidx.room.Query
import com.quyln.trieuphu.db.entites.Question

@Dao
interface QuestionDAO {
    @get:Query(
        ("SELECT * FROM (SELECT * FROM (SELECT * FROM QUESTION WHERE level = 1 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 2 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 3 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 4 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 5 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 6 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 7 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 8 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 9 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 10 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 11 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 12 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 13 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 14 ORDER BY RANDOM() LIMIT 1)\n" +
                "UNION SELECT * FROM (SELECT * FROM QUESTION WHERE level = 15 ORDER BY RANDOM() LIMIT 1)\n" +
                ")ORDER BY level ASC ")
    )
    val all: MutableList<Question?>?
}
