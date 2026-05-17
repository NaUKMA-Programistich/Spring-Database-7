package com.programistich.spring.entity

import jakarta.persistence.*
import java.sql.ResultSet

@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(name = "name")
    val name: String? = null,

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL])
    val addresses: List<Address> = emptyList()
)
