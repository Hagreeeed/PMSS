package com.example.lab7.domain.engine

import com.example.lab7.domain.model.SmartRule

data class RuleResult(
    /** Правила, умова яких виконується зараз. */
    val active: List<SmartRule>,
    /** Правила, умова яких щойно стала істинною: їхня дія виконується один раз. */
    val fired: List<SmartRule>,
)
