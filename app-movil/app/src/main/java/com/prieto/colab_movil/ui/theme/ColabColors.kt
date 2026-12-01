package com.prieto.colab_movil.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Estados aprobados: mismo contraste y significado en ambos modos. */
@Immutable
data class ColabTaskColors(
    val pending: Color = ColabPalette.TaskPending,
    val inProgress: Color = ColabPalette.TaskInProgress,
    val blocked: Color = ColabPalette.TaskBlocked,
    val completed: Color = ColabPalette.TaskCompleted,
    val onSelected: Color = ColabPalette.White,
    val unselected: Color = ColabPalette.TaskUnselected,
    val onUnselected: Color = ColabPalette.OnTaskUnselected
)

/** Roles propios que no deben confundirse con los roles estándar de Material. */
@Immutable
data class ColabColors(
    val tasks: ColabTaskColors = ColabTaskColors(),
    val brandAccent: Color = ColabPalette.BrandAccent,
    val onBrandAccent: Color = ColabPalette.White,
    val subtleText: Color = ColabPalette.Subtle,
    val success: Color = ColabPalette.Success,
    val successContainer: Color = ColabPalette.SuccessContainer,
    val onSuccessContainer: Color = ColabPalette.OnSuccessContainer,
    val destructiveText: Color = ColabPalette.OnErrorContainer,
    val notificationBadge: Color = ColabPalette.NotificationBadge,
    val onNotificationBadge: Color = ColabPalette.White,
    val formPrimaryContainer: Color = ColabPalette.FormPrimaryContainer,
    val formField: Color = ColabPalette.FormField,
    val formMuted: Color = ColabPalette.FormMuted,
    val formSuccess: Color = ColabPalette.FormSuccess,
    val formSuccessContainer: Color = ColabPalette.FormSuccessContainer,
    val formError: Color = ColabPalette.FormError,
    val planningMuted: Color = ColabPalette.PlanningMuted,
    val catalogOutline: Color = ColabPalette.CatalogOutline,
    val teamAvatar: Color = ColabPalette.TeamAvatar,
    val unreadNotification: Color = ColabPalette.UnreadNotification,
    val taskOutline: Color = ColabPalette.TaskOutline,
    val highPriorityContainer: Color = ColabPalette.HighPriorityContainer,
    val taskSummaryGradientEnd: Color = ColabPalette.TaskSummaryGradientEnd,
    val participantContainer: Color = ColabPalette.ParticipantContainer,
    val participantText: Color = ColabPalette.ParticipantText,
    val proposalContainer: Color = ColabPalette.ProposalContainer,
    val proposalText: Color = ColabPalette.ProposalText,
    val developmentContainer: Color = ColabPalette.DevelopmentContainer,
    val developmentText: Color = ColabPalette.DevelopmentText,
    val finishedContainer: Color = ColabPalette.FinishedContainer,
    val finishedText: Color = ColabPalette.FinishedText,
    val cancelledContainer: Color = ColabPalette.CancelledContainer,
    val cancelledText: Color = ColabPalette.CancelledText,
    val draftContainer: Color = ColabPalette.DraftContainer,
    val authPrimary: Color = ColabPalette.AuthPrimary,
    val onAuthPrimary: Color = ColabPalette.White,
    val authBackground: Color = ColabPalette.AuthBackground,
    val authText: Color = ColabPalette.AuthInk,
    val authMuted: Color = ColabPalette.AuthMuted,
    val loginField: Color = ColabPalette.LoginField,
    val loginErrorContainer: Color = ColabPalette.LoginErrorContainer,
    val authError: Color = ColabPalette.AuthError,
    val loginSuccess: Color = ColabPalette.LoginSuccess,
    val registerOutline: Color = ColabPalette.RegisterOutline,
    val registerErrorContainer: Color = ColabPalette.RegisterErrorContainer,
    val registerErrorField: Color = ColabPalette.RegisterErrorField,
    val registerSuccess: Color = ColabPalette.RegisterSuccess,
    val registerChip: Color = ColabPalette.RegisterChip,
    val registerErrorAction: Color = ColabPalette.RegisterErrorAction,
    val passwordWeak: Color = ColabPalette.PasswordWeak,
    val passwordTrack: Color = ColabPalette.PasswordTrack,
    // Se mantienen incluso en oscuro; el texto de la tarjeta también es fijo.
    val progressAccent: Color = ColabPalette.ProgressAccent,
    val progressNotice: Color = ColabPalette.ProgressNotice,
    val onProgressNotice: Color = ColabPalette.Muted,
    val userCard: Color = ColabPalette.SurfaceContainer,
    val onUserCard: Color = ColabPalette.Ink,
    val userCardMuted: Color = ColabPalette.Muted,
    val userAvatar: Color = ColabPalette.Brand,
    val onUserAvatar: Color = ColabPalette.White
)

internal val LightColabColors = ColabColors()

internal val DarkColabColors = ColabColors(
    subtleText = ColabPalette.DarkSubtle,
    success = ColabPalette.DarkSuccess,
    successContainer = ColabPalette.DarkSuccessContainer,
    onSuccessContainer = ColabPalette.DarkSuccess,
    destructiveText = ColabPalette.DarkError,
    formPrimaryContainer = ColabPalette.DarkPrimaryContainer,
    formField = ColabPalette.DarkSurfaceLow,
    formMuted = ColabPalette.DarkMuted,
    formSuccess = ColabPalette.DarkSuccess,
    formSuccessContainer = ColabPalette.DarkSuccessContainer,
    formError = ColabPalette.DarkError,
    planningMuted = ColabPalette.DarkSubtle,
    catalogOutline = ColabPalette.DarkOutlineVariant,
    teamAvatar = ColabPalette.DarkSurfaceHigh,
    unreadNotification = ColabPalette.DarkSurfaceContainer,
    taskOutline = ColabPalette.DarkOutlineVariant,
    highPriorityContainer = ColabPalette.DarkErrorContainer,
    taskSummaryGradientEnd = ColabPalette.DarkSurfaceLow,
    participantContainer = ColabPalette.DarkSuccessContainer,
    participantText = ColabPalette.DarkSuccess,
    proposalContainer = ColabPalette.DarkWarningContainer,
    proposalText = ColabPalette.DarkWarning,
    developmentContainer = ColabPalette.DarkInformationContainer,
    developmentText = ColabPalette.DarkInformation,
    finishedContainer = ColabPalette.DarkSuccessContainer,
    finishedText = ColabPalette.DarkSuccess,
    cancelledContainer = ColabPalette.DarkErrorContainer,
    cancelledText = ColabPalette.DarkError,
    draftContainer = ColabPalette.DarkSurfaceContainer,
    authPrimary = ColabPalette.DarkPrimary,
    onAuthPrimary = ColabPalette.DarkOnPrimary,
    authBackground = ColabPalette.DarkBackground,
    authText = ColabPalette.DarkInk,
    authMuted = ColabPalette.DarkMuted,
    loginField = ColabPalette.DarkSurfaceLow,
    loginErrorContainer = ColabPalette.DarkErrorContainer,
    authError = ColabPalette.DarkError,
    loginSuccess = ColabPalette.DarkSuccess,
    registerOutline = ColabPalette.DarkOutlineVariant,
    registerErrorContainer = ColabPalette.DarkErrorContainer,
    registerErrorField = ColabPalette.DarkSurfaceHigh,
    registerSuccess = ColabPalette.DarkSuccess,
    registerChip = ColabPalette.DarkSurfaceContainer,
    registerErrorAction = ColabPalette.DarkOnErrorContainer,
    passwordWeak = ColabPalette.DarkError,
    passwordTrack = ColabPalette.DarkSurfaceHighest
)

internal val LocalColabColors = staticCompositionLocalOf { LightColabColors }

object ColabTheme {
    val colors: ColabColors
        @Composable
        @ReadOnlyComposable
        get() = LocalColabColors.current
}