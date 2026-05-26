package com.sujay.fitness.profile

data class UserProfile(
  val uid: String,
  val email: String? = null,
  val displayName: String? = null,
  val createdAtMs: Long = System.currentTimeMillis(),
  val updatedAtMs: Long = System.currentTimeMillis(),

  // editable user fields
  val age: Int? = null,
  val heightCm: Int? = null,
  val weightKg: Double? = null,
  val goal: String? = null, // lose_weight | gain_muscle | endurance | general_fitness
  val activityLevel: String? = null, // low | medium | high
)

