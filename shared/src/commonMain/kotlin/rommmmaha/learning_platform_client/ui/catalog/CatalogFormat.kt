package rommmmaha.learning_platform_client.ui.catalog

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.math.roundToLong

import kmp_learning_platform_client.shared.generated.resources.Res
import kmp_learning_platform_client.shared.generated.resources.catalog_no_seats
import kmp_learning_platform_client.shared.generated.resources.catalog_price
import kmp_learning_platform_client.shared.generated.resources.catalog_seats

@Composable
internal fun priceLabel(price: Double): String =
  stringResource(Res.string.catalog_price, formatAmount(price))

@Composable
internal fun seatsLabel(seats: Int): String =
  if (seats <= 0) {
    stringResource(Res.string.catalog_no_seats)
  } else {
    pluralStringResource(Res.plurals.catalog_seats, seats, seats)
  }

internal fun formatAmount(value: Double): String {
  val cents = (value * 100).roundToLong().coerceAtLeast(0)
  val whole = (cents / 100).toString().reversed().chunked(3).joinToString(" ").reversed()
  return "$whole,${(cents % 100).toString().padStart(2, '0')}"
}

internal fun formatRating(value: Double): String {
  val rounded = (value * 10).roundToInt()
  return "${rounded / 10}.${rounded % 10}"
}

internal fun formatDate(iso: String): String {
  val parts = iso.substringBefore('T').split('-')
  return if (parts.size == 3) "${parts[2]}.${parts[1]}.${parts[0]}" else iso
}
