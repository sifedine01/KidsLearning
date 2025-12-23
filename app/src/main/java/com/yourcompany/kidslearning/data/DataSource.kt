package com.yourcompany.kidslearning.data

import com.yourcompany.kidslearning.data.model.Language
import com.yourcompany.kidslearning.data.model.Letter
import com.yourcompany.kidslearning.data.model.Vocabulary

object DataSource {
    
    fun getFrenchLetters(): List<Letter> {
        return listOf(
            Letter(1, "A", Language.FRENCH, "a.mp3"),
            Letter(2, "B", Language.FRENCH, "b.mp3"),
            Letter(3, "C", Language.FRENCH, "c.mp3"),
            Letter(4, "D", Language.FRENCH, "d.mp3"),
            Letter(5, "E", Language.FRENCH, "e.mp3"),
            Letter(6, "F", Language.FRENCH, "f.mp3"),
            Letter(7, "G", Language.FRENCH, "g.mp3"),
            Letter(8, "H", Language.FRENCH, "h.mp3"),
            Letter(9, "I", Language.FRENCH, "i.mp3"),
            Letter(10, "J", Language.FRENCH, "j.mp3"),
            Letter(11, "K", Language.FRENCH, "k.mp3"),
            Letter(12, "L", Language.FRENCH, "l.mp3"),
            Letter(13, "M", Language.FRENCH, "m.mp3"),
            Letter(14, "N", Language.FRENCH, "n.mp3"),
            Letter(15, "O", Language.FRENCH, "o.mp3"),
            Letter(16, "P", Language.FRENCH, "p.mp3"),
            Letter(17, "Q", Language.FRENCH, "q.mp3"),
            Letter(18, "R", Language.FRENCH, "r.mp3"),
            Letter(19, "S", Language.FRENCH, "s.mp3"),
            Letter(20, "T", Language.FRENCH, "t.mp3"),
            Letter(21, "U", Language.FRENCH, "u.mp3"),
            Letter(22, "V", Language.FRENCH, "v.mp3"),
            Letter(23, "W", Language.FRENCH, "w.mp3"),
            Letter(24, "X", Language.FRENCH, "x.mp3"),
            Letter(25, "Y", Language.FRENCH, "y.mp3"),
            Letter(26, "Z", Language.FRENCH, "z.mp3")
        )
    }
    
    fun getArabicLetters(): List<Letter> {
        return listOf(
            Letter(27, "أ", Language.ARABIC, "alif.mp3"),
            Letter(28, "ب", Language.ARABIC, "baa.mp3"),
            Letter(29, "ت", Language.ARABIC, "taa.mp3"),
            Letter(30, "ث", Language.ARABIC, "thaa.mp3"),
            Letter(31, "ج", Language.ARABIC, "jeem.mp3"),
            Letter(32, "ح", Language.ARABIC, "haa.mp3"),
            Letter(33, "خ", Language.ARABIC, "khaa.mp3"),
            Letter(34, "د", Language.ARABIC, "dal.mp3"),
            Letter(35, "ذ", Language.ARABIC, "thal.mp3"),
            Letter(36, "ر", Language.ARABIC, "raa.mp3"),
            Letter(37, "ز", Language.ARABIC, "zay.mp3"),
            Letter(38, "س", Language.ARABIC, "seen.mp3"),
            Letter(39, "ش", Language.ARABIC, "sheen.mp3"),
            Letter(40, "ص", Language.ARABIC, "saad.mp3"),
            Letter(41, "ض", Language.ARABIC, "daad.mp3"),
            Letter(42, "ط", Language.ARABIC, "taah.mp3"),
            Letter(43, "ظ", Language.ARABIC, "zhaah.mp3"),
            Letter(44, "ع", Language.ARABIC, "ayn.mp3"),
            Letter(45, "غ", Language.ARABIC, "ghayn.mp3"),
            Letter(46, "ف", Language.ARABIC, "faa.mp3"),
            Letter(47, "ق", Language.ARABIC, "qaf.mp3"),
            Letter(48, "ك", Language.ARABIC, "kaf.mp3"),
            Letter(49, "ل", Language.ARABIC, "lam.mp3"),
            Letter(50, "م", Language.ARABIC, "meem.mp3"),
            Letter(51, "ن", Language.ARABIC, "noon.mp3"),
            Letter(52, "ه", Language.ARABIC, "haaw.mp3"),
            Letter(53, "و", Language.ARABIC, "waw.mp3"),
            Letter(54, "ي", Language.ARABIC, "yaa.mp3")
        )
    }
    
    fun getFrenchVocabulary(): List<Vocabulary> {
        return listOf(
            Vocabulary(1, "AVION", "avion.png", "avion.mp3", Language.FRENCH, 1),
            Vocabulary(2, "ARBRE", "arbre.png", "arbre.mp3", Language.FRENCH, 1),
            Vocabulary(3, "BATEAU", "bateau.png", "bateau.mp3", Language.FRENCH, 2),
            Vocabulary(4, "CHAT", "chat.png", "chat.mp3", Language.FRENCH, 3),
            Vocabulary(5, "DRAGON", "dragon.png", "dragon.mp3", Language.FRENCH, 4),
            Vocabulary(6, "ELEPHANT", "elephant.png", "elephant.mp3", Language.FRENCH, 5),
            Vocabulary(7, "FLEUR", "fleur.png", "fleur.mp3", Language.FRENCH, 6),
            Vocabulary(8, "GATEAU", "gateau.png", "gateau.mp3", Language.FRENCH, 7),
            Vocabulary(9, "HELICOPTERE", "helicoptere.png", "helicoptere.mp3", Language.FRENCH, 8),
            Vocabulary(10, "ILE", "ile.png", "ile.mp3", Language.FRENCH, 9),
            Vocabulary(11, "JUPON", "jupon.png", "jupon.mp3", Language.FRENCH, 10),
            Vocabulary(12, "KIWI", "kiwi.png", "kiwi.mp3", Language.FRENCH, 11),
            Vocabulary(13, "LUNE", "lune.png", "lune.mp3", Language.FRENCH, 12),
            Vocabulary(14, "MAISON", "maison.png", "maison.mp3", Language.FRENCH, 13),
            Vocabulary(15, "NUAGE", "nuage.png", "nuage.mp3", Language.FRENCH, 14),
            Vocabulary(16, "ORANGE", "orange.png", "orange.mp3", Language.FRENCH, 15),
            Vocabulary(17, "POISSON", "poisson.png", "poisson.mp3", Language.FRENCH, 16),
            Vocabulary(18, "QUEUE", "queue.png", "queue.mp3", Language.FRENCH, 17),
            Vocabulary(19, "ROSE", "rose.png", "rose.mp3", Language.FRENCH, 18),
            Vocabulary(20, "SOLEIL", "soleil.png", "soleil.mp3", Language.FRENCH, 19),
            Vocabulary(21, "TABLE", "table.png", "table.mp3", Language.FRENCH, 20),
            Vocabulary(22, "USINE", "usine.png", "usine.mp3", Language.FRENCH, 21),
            Vocabulary(23, "VACHE", "vache.png", "vache.mp3", Language.FRENCH, 22),
            Vocabulary(24, "WAGON", "wagon.png", "wagon.mp3", Language.FRENCH, 23),
            Vocabulary(25, "XYLOPHONE", "xylophone.png", "xylophone.mp3", Language.FRENCH, 24),
            Vocabulary(26, "YACHT", "yacht.png", "yacht.mp3", Language.FRENCH, 25),
            Vocabulary(27, "ZEBRE", "zebre.png", "zebre.mp3", Language.FRENCH, 26)
        )
    }
    
    fun getArabicVocabulary(): List<Vocabulary> {
        return listOf(
            Vocabulary(28, "أسد", "asad.png", "asad.mp3", Language.ARABIC, 27),
            Vocabulary(29, "أرنب", "arnab.png", "arnab.mp3", Language.ARABIC, 27),
            Vocabulary(30, "بطة", "batta.png", "batta.mp3", Language.ARABIC, 28),
            Vocabulary(31, "تمر", "tamr.png", "tamr.mp3", Language.ARABIC, 29),
            Vocabulary(32, "طائرة", "taira.png", "taira.mp3", Language.ARABIC, 29),
            Vocabulary(33, "ثعلب", "thaalab.png", "thaalab.mp3", Language.ARABIC, 30),
            Vocabulary(34, "جمل", "jamal.png", "jamal.mp3", Language.ARABIC, 31),
            Vocabulary(35, "حصان", "hisan.png", "hisan.mp3", Language.ARABIC, 32),
            Vocabulary(36, "خروف", "kharoof.png", "kharoof.mp3", Language.ARABIC, 33),
            Vocabulary(37, "ديك", "dik.png", "dik.mp3", Language.ARABIC, 34),
            Vocabulary(38, "ضفدع", "dhifda.png", "dhifda.mp3", Language.ARABIC, 35),
            Vocabulary(39, "رمان", "rumman.png", "rumman.mp3", Language.ARABIC, 36),
            Vocabulary(40, "زرافة", "zarafa.png", "zarafa.mp3", Language.ARABIC, 37),
            Vocabulary(41, "سمكة", "samaka.png", "samaka.mp3", Language.ARABIC, 38),
            Vocabulary(42, "شمس", "shams.png", "shams.mp3", Language.ARABIC, 39),
            Vocabulary(43, "صندوق", "sundooq.png", "sundooq.mp3", Language.ARABIC, 40),
            Vocabulary(44, "ضرة", "dhura.png", "dhura.mp3", Language.ARABIC, 41),
            Vocabulary(45, "ظرف", "zharf.png", "zharf.mp3", Language.ARABIC, 43),
            Vocabulary(46, "عين", "ayn.png", "ayn.mp3", Language.ARABIC, 44),
            Vocabulary(47, "غزال", "ghazal.png", "ghazal.mp3", Language.ARABIC, 45),
            Vocabulary(48, "فأر", "faar.png", "faar.mp3", Language.ARABIC, 46),
            Vocabulary(49, "قلم", "qalam.png", "qalam.mp3", Language.ARABIC, 47),
            Vocabulary(50, "كلب", "kalb.png", "kalb.mp3", Language.ARABIC, 48),
            Vocabulary(51, "ليمون", "laymun.png", "laymun.mp3", Language.ARABIC, 49),
            Vocabulary(52, "موز", "mawz.png", "mawz.mp3", Language.ARABIC, 50),
            Vocabulary(53, "نحلة", "nahla.png", "nahla.mp3", Language.ARABIC, 51),
            Vocabulary(54, "هلال", "hilal.png", "hilal.mp3", Language.ARABIC, 52),
            Vocabulary(55, "وردة", "warda.png", "warda.mp3", Language.ARABIC, 53),
            Vocabulary(56, "يد", "yad.png", "yad.mp3", Language.ARABIC, 54)
        )
    }
}