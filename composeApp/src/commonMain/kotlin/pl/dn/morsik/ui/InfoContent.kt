package pl.dn.morsik.ui

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import pl.dn.morsik.resources.Res
import pl.dn.morsik.resources.about_authors
import pl.dn.morsik.resources.about_authors_title
import pl.dn.morsik.resources.about_description
import pl.dn.morsik.resources.about_license
import pl.dn.morsik.resources.about_license_title
import pl.dn.morsik.resources.about_source_title
import pl.dn.morsik.resources.about_team
import pl.dn.morsik.resources.about_version_title
import pl.dn.morsik.resources.statement_date
import pl.dn.morsik.resources.statement_intro
import pl.dn.morsik.resources.statement_limits
import pl.dn.morsik.resources.statement_limits_title
import pl.dn.morsik.resources.statement_provided
import pl.dn.morsik.resources.statement_provided_title
import pl.dn.morsik.resources.statement_scope
import pl.dn.morsik.resources.statement_status
import pl.dn.morsik.resources.statement_status_title

private const val PROJECT_URL = "https://github.com/krzysiecc/pwr-eng-7th-mip"

// `link` jest pokazywany jako ikona GitHuba.
data class InfoSection(
    val title: String? = null,
    val paragraphs: List<String> = emptyList(),
    val bullets: Boolean = false,
    val link: String? = null,
)

@Composable
fun accessibilityStatement(version: String) = listOf(
    InfoSection(
        paragraphs = listOf(
            stringResource(Res.string.statement_intro),
            stringResource(Res.string.statement_scope, version),
            stringResource(Res.string.statement_date),
        ),
    ),
    InfoSection(
        title = stringResource(Res.string.statement_status_title),
        paragraphs = listOf(stringResource(Res.string.statement_status)),
    ),
    InfoSection(
        title = stringResource(Res.string.statement_provided_title),
        paragraphs = stringArrayResource(Res.array.statement_provided),
        bullets = true,
    ),
    InfoSection(
        title = stringResource(Res.string.statement_limits_title),
        paragraphs = stringArrayResource(Res.array.statement_limits),
        bullets = true,
    ),
)

@Composable
fun aboutSections(version: String) = listOf(
    InfoSection(paragraphs = listOf(stringResource(Res.string.about_description))),
    InfoSection(title = stringResource(Res.string.about_version_title), paragraphs = listOf(version)),
    InfoSection(
        title = stringResource(Res.string.about_authors_title),
        paragraphs = listOf(stringResource(Res.string.about_authors), stringResource(Res.string.about_team)),
    ),
    InfoSection(title = stringResource(Res.string.about_source_title), link = PROJECT_URL),
    InfoSection(
        title = stringResource(Res.string.about_license_title),
        paragraphs = listOf(stringResource(Res.string.about_license)),
    ),
)
