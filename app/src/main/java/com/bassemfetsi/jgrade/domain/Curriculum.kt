package com.bassemfetsi.jgrade.domain

/**
 * 2025-2026 Master curricula, evaluation and units taken from the official canevas. Subject ids are database keys: never change them.
 * To add a specialization or subject, add it here; no other code needs to change.
 */
object Curriculum {
    private val si = Specialization("si", "Sécurité Informatique", listOf(
        Semester("si.s1", 1, listOf(
            Subject("si.s1.algo", "Algorithmique avancée et complexité", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("si.s1.bda", "Bases de données avancées", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("si.s1.crypto-math", "Outils mathématiques pour la cryptographie", 3, 4, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("si.s1.ai-cyber", "Intelligence artificielle pour la cybersécurité", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("si.s1.intro-sec", "Introduction à la sécurité informatique", 2, 5, Assessment.TD_EXAM, TeachingUnit.UEM),
            Subject("si.s1.ethical-hacking", "Piratage éthique et défense des systèmes", 2, 4, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("si.s1.devops", "DevOps", 1, 2, Assessment.TP_EXAM, TeachingUnit.UET),
            Subject("si.s1.elective", "Matière au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("si.s2", 2, listOf(
            Subject("si.s2.crypto", "Cryptographie et sécurité", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("si.s2.db-forensics", "Sécurité et criminalistique des bases de données", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("si.s2.net-sec", "Réseaux avancés et sécurité", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("si.s2.cybercrime", "Cybercriminalité", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("si.s2.media-forensics", "Forensiques multimédia et sécurité", 2, 4, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("si.s2.iot-sec", "Sécurité de l'IoT", 2, 5, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("si.s2.project-mgmt", "Gestion de projets informatiques", 1, 2, Assessment.TP_EXAM, TeachingUnit.UET),
            Subject("si.s2.elective", "Matière au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("si.s3", 3, listOf(
            Subject("si.s3.os-sec", "Sécurité des systèmes d'exploitation", 3, 4, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("si.s3.cloud-sec", "Virtualisation, Cloud Computing et sécurité", 3, 5, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("si.s3.authn", "Authentification et contrôle d’accès", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("si.s3.web-sec", "Sécurité des applications Web et mobiles", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("si.s3.forensics", "Criminalistique numérique", 2, 4, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("si.s3.distributed", "Programmation et sûreté des systèmes répartis", 2, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEM),
            Subject("si.s3.research", "Méthodologie de recherche", 1, 2, Assessment.EXAM_ONLY, TeachingUnit.UET),
            Subject("si.s3.elective", "Matière au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("si.s4", 4, listOf(
            Subject("si.s4.pfe", "PFE avec Mémoire", 18, 30, Assessment.EXAM_ONLY),
        )),
    ))

    private val ia = Specialization("ia", "Intelligence Artificielle", listOf(
        Semester("ia.s1", 1, listOf(
            Subject("ia.s1.algo", "Algorithmique Avancée et Complexité", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s1.bda", "Bases de Données Avancées", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s1.ml", "Machine Learning", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s1.knowledge", "Représentation des connaissances et Raisonnement", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s1.data-analysis", "Analyse de Données", 2, 5, Assessment.TD_EXAM, TeachingUnit.UEM),
            Subject("ia.s1.optimization", "Méthodes d'optimisation", 2, 4, Assessment.TD_EXAM, TeachingUnit.UEM),
            Subject("ia.s1.networks", "Réseaux avancés", 1, 2, Assessment.TP_EXAM, TeachingUnit.UET),
            Subject("ia.s1.elective", "Un module au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("ia.s2", 2, listOf(
            Subject("ia.s2.dl", "Deep Learning", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s2.mas", "Systèmes Multi-Agents", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s2.vision", "Vision par ordinateur", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s2.uncertainty", "Gestion de l'incertain", 3, 4, Assessment.TD_EXAM, TeachingUnit.UEF),
            Subject("ia.s2.simulation", "Modélisation et simulation", 2, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEM),
            Subject("ia.s2.cloud", "Virtualisation et Cloud", 2, 4, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("ia.s2.project-mgmt", "Gestion de projets informatiques", 1, 2, Assessment.TP_EXAM, TeachingUnit.UET),
            Subject("ia.s2.elective", "Un module au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("ia.s3", 3, listOf(
            Subject("ia.s3.genai", "Intelligence artificielle générative", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s3.metaheuristics", "Méta-heuristiques et algorithmes évolutionnaires", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s3.rl", "Apprentissage par Renforcement", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s3.patterns", "Reconnaissance des formes", 3, 3, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("ia.s3.nlp", "Natural Language Processing", 2, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEM),
            Subject("ia.s3.constraints", "Programmation par Contraintes", 2, 4, Assessment.TD_EXAM, TeachingUnit.UEM),
            Subject("ia.s3.research", "Méthodologies de recherche", 1, 2, Assessment.EXAM_ONLY, TeachingUnit.UET),
            Subject("ia.s3.elective", "Un module au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("ia.s4", 4, listOf(
            Subject("ia.s4.pfe", "PFE avec Mémoire", 18, 30, Assessment.EXAM_ONLY),
        )),
    ))

    private val sd = Specialization("sd", "Science des Données", listOf(
        Semester("sd.s1", 1, listOf(
            Subject("sd.s1.algo", "Algorithmique Avancée et Complexité", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s1.bda", "Bases de Données Avancées", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s1.statistics", "Statistiques et probabilités avancées", 3, 4, Assessment.TD_EXAM, TeachingUnit.UEF),
            Subject("sd.s1.ml", "Machine Learning", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s1.ds-programming", "Programmation pour la science des données", 2, 5, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("sd.s1.data-analysis", "Analyse de données", 2, 4, Assessment.TD_EXAM, TeachingUnit.UEM),
            Subject("sd.s1.networks", "Réseaux avancés", 1, 2, Assessment.TP_EXAM, TeachingUnit.UET),
            Subject("sd.s1.elective", "Une matière au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("sd.s2", 2, listOf(
            Subject("sd.s2.bigdata", "Big data Analytics", 3, 5, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s2.db-admin", "Architecture et administration des bases de données", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s2.warehouses", "Entrepôts et préparation de données", 3, 5, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s2.dl", "Deep learning", 3, 4, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s2.parallel", "Algorithmique parallèle et distribuée", 2, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEM),
            Subject("sd.s2.cloud", "Virtualisation et Cloud Computing", 2, 4, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("sd.s2.project-mgmt", "Gestion de projets informatiques", 1, 2, Assessment.TP_EXAM, TeachingUnit.UET),
            Subject("sd.s2.elective", "Une matière au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("sd.s3", 3, listOf(
            Subject("sd.s3.data-sec", "Sécurité des données", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s3.visualization", "Visualisation avancée de données", 3, 5, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s3.decision", "Systèmes d’aide à la décision", 3, 4, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s3.modeling", "Modélisation et optimisation", 3, 4, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("sd.s3.nlp", "Natural Language Processing", 2, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEM),
            Subject("sd.s3.gpu", "Calcul GPU", 2, 4, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("sd.s3.research", "Méthodologie de recherche", 1, 2, Assessment.EXAM_ONLY, TeachingUnit.UET),
            Subject("sd.s3.elective", "Une matière au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("sd.s4", 4, listOf(
            Subject("sd.s4.pfe", "PFE avec Mémoire", 18, 30, Assessment.EXAM_ONLY),
        )),
    ))

    private val rsd = Specialization("rsd", "Réseaux et Systèmes Distribués", listOf(
        Semester("rsd.s1", 1, listOf(
            Subject("rsd.s1.algo", "Algorithmique Avancée et Complexité", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s1.bda", "Bases de Données Avancées", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s1.networks1", "Réseaux Avancés 1", 3, 4, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s1.distributed1", "Systèmes Distribués 1", 3, 4, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s1.data-analysis", "Analyse de Données", 2, 4, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("rsd.s1.net-simulation", "Modélisation et Simulation des Réseaux", 2, 5, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("rsd.s1.iot", "Introduction à l’Internet des Objets", 1, 2, Assessment.EXAM_ONLY, TeachingUnit.UET),
            Subject("rsd.s1.elective", "Un module au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("rsd.s2", 2, listOf(
            Subject("rsd.s2.networks2", "Réseaux Avancés 2", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s2.wireless", "Réseaux sans Fil", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s2.distributed2", "Systèmes Distribués 2", 3, 4, Assessment.TD_EXAM, TeachingUnit.UEF),
            Subject("rsd.s2.specification", "Modèles de spécification des systèmes distribués", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s2.qos", "Qualité des services dans les réseaux", 2, 4, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("rsd.s2.ml", "Machine learning", 2, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEM),
            Subject("rsd.s2.project-mgmt", "Gestion de projets informatiques", 1, 2, Assessment.TP_EXAM, TeachingUnit.UET),
            Subject("rsd.s2.elective", "Un module au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("rsd.s3", 3, listOf(
            Subject("rsd.s3.mobile", "Réseaux mobiles", 3, 5, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s3.cloud-sec", "Virtualisation, Cloud Computing et Sécurité", 3, 5, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s3.dist-apps", "Développement d’Applications Distribuées", 3, 4, Assessment.TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s3.crypto", "Cryptographie et Sécurité Informatique", 3, 4, Assessment.TD_TP_EXAM, TeachingUnit.UEF),
            Subject("rsd.s3.admin", "Administration des Systèmes et des Réseaux", 2, 5, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("rsd.s3.protocols", "Spécification et Vérification des Protocoles", 2, 4, Assessment.TP_EXAM, TeachingUnit.UEM),
            Subject("rsd.s3.research", "Méthodologies de recherche", 1, 2, Assessment.EXAM_ONLY, TeachingUnit.UET),
            Subject("rsd.s3.elective", "Un module au choix", 1, 1, Assessment.EXAM_ONLY, TeachingUnit.UED, elective = true),
        )),
        Semester("rsd.s4", 4, listOf(
            Subject("rsd.s4.pfe", "Mémoire", 18, 30, Assessment.EXAM_ONLY),
        )),
    ))

    val specializations: List<Specialization> = listOf(si, ia, sd, rsd)
    val semesters: List<Semester> = specializations.flatMap { it.semesters }
    val subjects: Map<String, Subject> = semesters.flatMap { it.subjects }.associateBy { it.id }

    fun specialization(id: String) = specializations.firstOrNull { it.id == id }
    fun semester(id: String) = semesters.firstOrNull { it.id == id }
}
