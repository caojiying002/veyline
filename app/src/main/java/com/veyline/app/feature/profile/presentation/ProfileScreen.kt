package com.veyline.app.feature.profile.presentation

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Grid
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.veyline.app.R
import com.veyline.app.feature.profile.domain.model.Membership
import com.veyline.app.feature.profile.domain.model.UserProfile
import com.veyline.app.feature.profile.domain.model.VipExpiry
import com.veyline.app.ui.components.AppButton
import com.veyline.app.ui.components.AppCard
import com.veyline.app.ui.components.AppErrorContent
import com.veyline.app.ui.components.AppLoadingContent
import com.veyline.app.ui.error.UiError
import com.veyline.app.ui.theme.CardContentPaddingHorizontal
import com.veyline.app.ui.theme.DefaultHorizontalSpace
import com.veyline.app.ui.theme.DividerHeightHalf
import com.veyline.app.ui.theme.SpacingExtraLarge
import com.veyline.app.ui.theme.SpacingExtraSmall
import com.veyline.app.ui.theme.SpacingLarge
import com.veyline.app.ui.theme.SpacingMedium
import com.veyline.app.ui.theme.SpacingSmall
import com.veyline.app.ui.theme.ToolbarHeight
import com.veyline.app.ui.theme.VeylineTextStyles
import com.veyline.app.ui.theme.VeylineTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val VIEW_MODEL_KEY = "profile"

/** 资料卡片设置一个最小高度，避免卡片过扁 */
private val ProfileCardMinHeight = 180.dp

private val ProfileStatsMinHeight = 80.dp

private val ProfileIconSize = 16.sp

/** 功能菜单的列数，每行等宽排列 */
private const val ProfileMenuColumnCount = 4

/** 功能菜单图标的显示大小，使用 dp 不随字体缩放 */
private val ProfileMenuIconSize = 32.dp

/**
 * 个人中心的功能菜单项，按网格从左到右、从上到下的顺序声明
 *
 * @property requireLogin 点击前是否需要已登录，未登录时引导到登录页
 */
enum class ProfileMenuItem(
    @DrawableRes val iconRes: Int,
    @StringRes val labelRes: Int,
    val requireLogin: Boolean,
) {
    PostInfo(R.drawable.ic_post_info, R.string.profile_menu_post_info, requireLogin = true),
    MyInfo(R.drawable.ic_my_info, R.string.profile_menu_my_info, requireLogin = true),
    MyFavorite(R.drawable.ic_my_favorite, R.string.profile_menu_my_favorite, requireLogin = true),
    VipUpgrade(R.drawable.ic_vip_upgrade, R.string.profile_menu_vip_upgrade, requireLogin = true),
    EditProfile(R.drawable.ic_edit_profile, R.string.profile_menu_edit_profile, requireLogin = true),
    PointsRule(R.drawable.ic_points_rule, R.string.profile_menu_points_rule, requireLogin = false),
    Help(R.drawable.ic_help, R.string.profile_menu_help, requireLogin = false),
    Contact(R.drawable.ic_contact, R.string.profile_menu_contact, requireLogin = false),
    Logout(R.drawable.ic_logout, R.string.profile_menu_logout, requireLogin = true),
}

@Composable
fun ProfileRoute(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(
        key = VIEW_MODEL_KEY,
    ),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoggedIn = uiState.accountState is ProfileAccountState.LoggedIn

    LaunchedEffect(viewModel) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                // TODO
            }
        }
    }

    ProfileScreen(
        uiState = uiState,
        onLoginClick = onNavigateToLogin,
        onRegisterClick = onNavigateToRegister,
        onRefreshClick = { viewModel.onAction(ProfileAction.Refresh) },
        onRetryClick = { viewModel.onAction(ProfileAction.Retry) },
        onMenuClick = { item ->
            when {
                // 边界防御：登录状态读取完成前忽略点击，避免误跳转登录页
                uiState.accountState == ProfileAccountState.Initializing -> Unit

                // 需要登录但未登录，先引导登录
                item.requireLogin && !isLoggedIn -> onNavigateToLogin()

                item == ProfileMenuItem.Logout -> {
                    // TODO 补充退出登录确认 Dialog
                    viewModel.onAction(ProfileAction.Logout)
                }

                // 其余菜单对应的页面尚未实现
                else -> {
                    Toast.makeText(
                        context,
                        R.string.feature_not_available_yet,
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        },
        modifier = modifier,
    )
}

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onRetryClick: () -> Unit,
    onMenuClick: (ProfileMenuItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VeylineTheme.colors.background)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                ),
            ),
    ) {
        ProfileTopBar()

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // 未登录卡片或已登录资料区域
            ProfileAccountSection(
                accountState = uiState.accountState,
                onLoginClick = onLoginClick,
                onRegisterClick = onRegisterClick,
                onRefreshClick = onRefreshClick,
                onRetryClick = onRetryClick,
                modifier = Modifier.padding(
                    horizontal = DefaultHorizontalSpace,
                    vertical = DividerHeightHalf,
                ),
            )

            // 功能菜单
            ProfileMenuSection(
                isLoggedIn = uiState.accountState is ProfileAccountState.LoggedIn,
                onMenuClick = onMenuClick,
                modifier = Modifier.padding(
                    horizontal = DefaultHorizontalSpace,
                    vertical = DividerHeightHalf,
                ),
            )
        }
    }
}

@Composable
private fun ProfileTopBar(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ToolbarHeight)
            .padding(
                horizontal = SpacingLarge,
                vertical = SpacingMedium,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = VeylineTextStyles.Title,
            color = VeylineTheme.colors.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() }
        )
    }
}

/**
 * 个人中心顶部的账号区域，按账号状态显示未登录卡片或已登录卡片；初始化中不显示内容
 */
@Composable
private fun ProfileAccountSection(
    accountState: ProfileAccountState,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (accountState) {
        ProfileAccountState.Initializing -> {
            // 读取DataStore时什么都不画，但大概率会让ProfileAccountSection下方的功能菜单在加载成功时出现跳跃，待优化
            // 可能用一个AppCard + heightIn(min)实现？
        }

        ProfileAccountState.LoggedOut ->
            ProfileLoggedOutCard(
                onLoginClick = onLoginClick,
                onRegisterClick = onRegisterClick,
                modifier = modifier,
            )

        is ProfileAccountState.LoggedIn -> {
            ProfileLoggedInCard(
                loadState = accountState.loadState,
                onRefreshClick = onRefreshClick,
                onRetryClick = onRetryClick,
                modifier = modifier,
            )
        }
    }
}

/**
 * 未登录时的个人中心卡片，引导用户登录或注册
 *
 * @param onLoginClick 点击登录按钮时执行的操作
 * @param onRegisterClick 点击注册按钮时执行的操作
 */
@Composable
private fun ProfileLoggedOutCard(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            horizontal = CardContentPaddingHorizontal,
            vertical = SpacingExtraLarge,
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.profile_logged_out_title),
                style = VeylineTextStyles.Title,
                color = VeylineTheme.colors.textContent,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,   // 多行时避免左对齐
            )

            Spacer(modifier = Modifier.height(SpacingLarge))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppButton(
                    text = stringResource(R.string.action_login),
                    onClick = onLoginClick,
                )

                AppButton(
                    text = stringResource(R.string.action_register),
                    onClick = onRegisterClick,
                )
            }
        }
    }
}

/**
 * 已登录时的个人资料卡片，按加载状态显示加载中、错误提示或资料内容
 *
 * @param onRefreshClick 普通用户升级VIP后点击刷新资料时执行的操作
 * @param onRetryClick 加载失败后点击重试时执行的操作
 */
@Composable
private fun ProfileLoggedInCard(
    loadState: ProfileLoadState,
    onRefreshClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        when (loadState) {
            ProfileLoadState.Loading ->
                AppLoadingContent(modifier = Modifier.heightIn(min = ProfileCardMinHeight))

            is ProfileLoadState.Error ->
                AppErrorContent(
                    message = when (loadState.error) {
                        UiError.Connection -> stringResource(R.string.error_connection)
                        UiError.Technical -> stringResource(R.string.error_technical)
                        is UiError.DisplayReady -> loadState.error.message
                    }, // TODO 全项目抽取工具函数，实际企业开发中还需要考虑 View 体系使用
                    onRetryClick = onRetryClick,
                    modifier = Modifier.heightIn(min = ProfileCardMinHeight),
                )

            is ProfileLoadState.Success ->
                ProfileInfoContent(
                    profile = loadState.profile,
                    onRefreshClick = onRefreshClick,
                )
        }
    }
}

/**
 * 个人资料加载成功后的卡片内容：欢迎语、会员身份、有效期或升级提示，以及积分统计
 *
 * @param onRefreshClick 普通用户升级VIP后点击刷新资料时执行的操作
 */
@Composable
private fun ProfileInfoContent(
    profile: UserProfile,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val isVip = profile.membership is Membership.Vip

        // 欢迎标题
        Text(
            text = stringResource(
                if (isVip) {
                    R.string.profile_welcome_vip
                } else {
                    R.string.profile_welcome_regular
                },
            ),
            style = VeylineTextStyles.Title,
            color = VeylineTheme.colors.textContent,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = SpacingMedium),
        )

        // 用户名与会员身份
        Row(
            modifier = Modifier.padding(vertical = SpacingMedium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileIconText(
                iconRes = R.drawable.ic_user,
                text = profile.name,
                // 会员标签优先测量，长用户名只占剩余宽度
                modifier = Modifier.weight(1f, fill = false),
            )

            ProfileIconText(
                iconRes = R.drawable.ic_vip,
                text = stringResource(
                    if (isVip) {
                        R.string.profile_membership_vip
                    } else {
                        R.string.profile_membership_regular
                    },
                ),
                textColor = if (isVip) VeylineTheme.colors.primary else VeylineTheme.colors.textContent,
            )
        }

        // 普通用户显示升级提示，VIP 显示有效期
        when (val membership = profile.membership) {
            Membership.Regular -> {
                // 升级提示
                Text(
                    text = stringResource(R.string.profile_upgrade_hint),
                    style = VeylineTextStyles.Body,
                    color = VeylineTheme.colors.primary,
                    textAlign = TextAlign.Center,
                )

                // 升级后手动刷新资料
                Text(
                    text = stringResource(R.string.profile_refresh_after_upgrade),
                    style = VeylineTextStyles.Body,
                    color = VeylineTheme.colors.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClick = onRefreshClick,
                        )
                        // padding 放在 clickable 之后，内边距也算点击区域
                        .padding(SpacingMedium),
                )
            }

            is Membership.Vip -> {
                val expiryText = when (val expiry = membership.expiry) {
                    // 有效期未知时不显示
                    VipExpiry.Unknown -> null

                    VipExpiry.Permanent -> stringResource(R.string.profile_vip_expiry_permanent)

                    is VipExpiry.Until -> stringResource(
                        R.string.profile_vip_expiry_until,
                        formatExpiryDate(expiry.expiresAtMillis),
                    )
                }

                // 会员有效期
                if (expiryText != null) {
                    ProfileIconText(
                        iconRes = R.drawable.ic_time,
                        text = expiryText,
                        modifier = Modifier.padding(vertical = SpacingMedium),
                        iconContentDescription = stringResource(R.string.profile_vip_expiry_description),
                    )
                }
            }
        }

        // 分割线
        HorizontalDivider(
            thickness = Dp.Hairline,
            color = VeylineTheme.colors.simpleListItemDivider,
        )

        // 积分与信息数量统计
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ProfileStatsMinHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 积分
            ProfileStatItem(
                value = profile.score,
                labelRes = R.string.profile_stat_score,
                modifier = Modifier.weight(1f),
            )

            // 已发布的信息数量
            ProfileStatItem(
                value = profile.publishedInfoCount,
                labelRes = R.string.profile_stat_published_info,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * 图标加单行文字，图标颜色跟随文字颜色，读屏时合并为一个焦点
 *
 * @param iconContentDescription 图标有独立含义时传入，纯装饰的图标传 null
 */
@Composable
private fun ProfileIconText(
    @DrawableRes iconRes: Int,
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = VeylineTheme.colors.textContent,
    iconContentDescription: String? = null,
) {
    val iconSize = with(LocalDensity.current) { ProfileIconSize.toDp() }

    Row(
        // 合并语义，读屏时连读图标描述和文字
        modifier = modifier
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = SpacingSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        Icon(
            painter = painterResource(iconRes),
            tint = textColor,
            contentDescription = iconContentDescription,
            modifier = Modifier.size(iconSize),
        )

        Spacer(modifier = Modifier.width(SpacingExtraSmall))

        Text(
            text = text,
            style = VeylineTextStyles.Body,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 数值在上、名称在下的统计项，读屏时合并为一个焦点 */
@Composable
private fun ProfileStatItem(
    value: Int,
    @StringRes labelRes: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        // 合并语义，读屏时连读数值和名称
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value.toString(),
            style = VeylineTextStyles.ItemTitle,
            color = VeylineTheme.colors.textContent,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )

        Spacer(modifier = Modifier.height(SpacingSmall))

        Text(
            text = stringResource(labelRes),
            style = VeylineTextStyles.Body,
            color = VeylineTheme.colors.textContent,
            maxLines = 1,
        )
    }
}

/**
 * 个人中心的功能菜单区域，未登录时不显示“退出登录”
 */
@Composable
private fun ProfileMenuSection(
    isLoggedIn: Boolean,
    onMenuClick: (ProfileMenuItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val menuItems = ProfileMenuItem.entries.filter { isLoggedIn || it != ProfileMenuItem.Logout }

    AppCard(modifier = modifier) {
        Grid(
            config = {
                // 4 列等宽，行高由内容决定
                repeat(ProfileMenuColumnCount) {
                    column(1.fr)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            menuItems.forEach { item ->
                ProfileMenuCell(
                    iconRes = item.iconRes,
                    labelRes = item.labelRes,
                    onClick = { onMenuClick(item) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** 功能菜单中的单个菜单格，图标在上、文案在下 */
@Composable
private fun ProfileMenuCell(
    @DrawableRes iconRes: Int,
    @StringRes labelRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = SpacingSmall, vertical = SpacingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 无障碍：图标仅装饰，避免重复朗读菜单标题
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = VeylineTheme.colors.primary,
            modifier = Modifier.size(ProfileMenuIconSize),
        )

        Spacer(modifier = Modifier.height(SpacingMedium))

        Text(
            text = stringResource(labelRes),
            style = VeylineTextStyles.Body,
            color = VeylineTheme.colors.textContent,
            textAlign = TextAlign.Center,
        )
    }
}

/** 按设备当前时区，把 Unix 毫秒时间戳格式化为 yyyy-MM-dd */
private fun formatExpiryDate(expiresAtMillis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(expiresAtMillis))

