/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.feature

import java.util.Locale
import org.kde.kdeconnect.feature.media.data.remote.LrcLibClient
import org.kde.kdeconnect.feature.media.data.remote.TmdbClient
import org.kde.kdeconnect.feature.media.data.remote.TmdbConfig
import org.kde.kdeconnect.feature.media.data.repository.AudioOutputRepositoryImpl
import org.kde.kdeconnect.feature.media.data.repository.CatalogRepositoryImpl
import org.kde.kdeconnect.feature.media.data.repository.LyricsRepositoryImpl
import org.kde.kdeconnect.feature.media.data.repository.PlayerRepositoryImpl
import org.kde.kdeconnect.feature.media.data.repository.VideoMarksRepositoryImpl
import org.kde.kdeconnect.feature.media.domain.repository.AudioOutputRepository
import org.kde.kdeconnect.feature.media.domain.repository.CatalogRepository
import org.kde.kdeconnect.feature.media.domain.repository.LyricsRepository
import org.kde.kdeconnect.feature.media.domain.repository.PlayerRepository
import org.kde.kdeconnect.feature.media.domain.repository.VideoMarksRepository
import org.kde.kdeconnect.feature.media.domain.usecase.EnableLyricsUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.FindCatalogColorUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.FindCoverColorUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.FindMediaInfoUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetContinueUrlUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetEpisodesUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetFilmUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetMediaRemoteUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.GetShowUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveAudioOutputsUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveCatalogConsentUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveCatalogUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveIsIdentifiedUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveLyricsUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveMediaRemoteUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveVideoMarksUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.OpenPageOnDeviceUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SavePickUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SearchCatalogUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SelectPlayerUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SendAudioOutputCommandUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SendPlayerCommandUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SetCatalogConsentUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SetPlayerOnScreenUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SetVideoModeUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.StepOutputVolumeUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ToggleFullscreenUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.ToggleSubtitlesUseCase
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogViewModel
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyViewModel
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsViewModel
import org.kde.kdeconnect.feature.media.presentation.outputs.AudioOutputsViewModel
import org.kde.kdeconnect.feature.media.presentation.player.PlayerViewModel
import org.kde.kdeconnect.plugins.mpris.AlbumArtCache
import org.kde.kdeconnect.plugins.mpris.MprisMediaSession
import org.kde.kdeconnect.plugins.mpris.MprisNotificationFactory
import org.kde.kdeconnect_tp.BuildConfig
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Without a key of its own, the app can't ask the service about films. */
internal val hasFilmCatalog: Boolean = BuildConfig.TMDB_API_KEY.isNotEmpty()

val mediaModule = module {
    single { AlbumArtCache(androidContext(), get()) }
    single { MprisMediaSession(androidContext(), get(), MprisNotificationFactory(androidContext(), get())) }

    single<PlayerRepository> { PlayerRepositoryImpl(androidContext(), get(), get(), get()) }
    single<AudioOutputRepository> { AudioOutputRepositoryImpl(get()) }
    single<VideoMarksRepository> { VideoMarksRepositoryImpl() }
    single { LrcLibClient(get()) }
    single<LyricsRepository> { LyricsRepositoryImpl(androidContext(), get()) }
    single {
        val config = TmdbConfig(
            key = BuildConfig.TMDB_API_KEY,
            baseUrl = BuildConfig.TMDB_API_URL,
            imageUrl = BuildConfig.TMDB_IMAGE_URL,
            language = Locale.getDefault().toLanguageTag(),
        )
        TmdbClient(config, get())
    }
    single<CatalogRepository> { CatalogRepositoryImpl(androidContext(), get(), get(), get(), hasFilmCatalog) }

    factoryOf(::GetMediaRemoteUseCase)
    factoryOf(::ObserveMediaRemoteUseCase)
    factoryOf(::SendPlayerCommandUseCase)
    factoryOf(::SelectPlayerUseCase)
    factoryOf(::SetPlayerOnScreenUseCase)
    factoryOf(::GetContinueUrlUseCase)
    factoryOf(::ToggleSubtitlesUseCase)
    factoryOf(::ToggleFullscreenUseCase)
    factoryOf(::SetVideoModeUseCase)
    factoryOf(::ObserveVideoMarksUseCase)
    factoryOf(::ObserveIsIdentifiedUseCase)
    factoryOf(::FindCoverColorUseCase)
    factoryOf(::ObserveAudioOutputsUseCase)
    factoryOf(::SendAudioOutputCommandUseCase)
    factoryOf(::StepOutputVolumeUseCase)
    factoryOf(::ObserveLyricsUseCase)
    factoryOf(::EnableLyricsUseCase)
    factoryOf(::FindMediaInfoUseCase)
    factoryOf(::ObserveCatalogUseCase)
    factoryOf(::ObserveCatalogConsentUseCase)
    factoryOf(::SetCatalogConsentUseCase)
    factoryOf(::SavePickUseCase)
    factoryOf(::SearchCatalogUseCase)
    factoryOf(::GetShowUseCase)
    factoryOf(::GetEpisodesUseCase)
    factoryOf(::GetFilmUseCase)
    factoryOf(::FindCatalogColorUseCase)
    factoryOf(::OpenPageOnDeviceUseCase)

    viewModel { (deviceId: String, playerName: String) ->
        PlayerViewModel(
            deviceId, playerName, get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(),
            get(),
        )
    }
    viewModelOf(::LyricsViewModel)
    viewModelOf(::CatalogViewModel)
    viewModelOf(::IdentifyViewModel)
    viewModelOf(::AudioOutputsViewModel)
}
