package com.example.model

/**
 * 2-tier explanation attached to EVERY parameter, Master Slider, and A/B Duel:
 * - Always-visible `oneLiner` (1 crisp plain-Vietnamese sentence)
 * - Tap-to-expand 4 deep blocks: `plainMeaning`, `inGameFeel`, `increaseWhen` / `decreaseWhen`, `formulaMath`
 */
data class RichParamExplanation(
    val oneLiner: String,
    val plainMeaning: String,
    val inGameFeel: String,
    val increaseWhen: String,
    val decreaseWhen: String,
    val formulaMath: String
)

data class FormulaDuelSpec(
    val duelId: FormulaDuelId,
    val title: String,
    val subtitle: String,
    val oneLineVerdict: String,
    val optionATitle: String,
    val optionAShort: String,
    val optionAPros: String,
    val optionAMath: String,
    val optionBTitle: String,
    val optionBShort: String,
    val optionBPros: String,
    val optionBMath: String,
    val combatExample: String,
    val whenToPickA: String,
    val whenToPickB: String
)

object ParameterExplainCatalog {

    val duelSpecs: List<FormulaDuelSpec> = listOf(
        FormulaDuelSpec(
            duelId = FormulaDuelId.BASE_CURVE,
            title = "01 · Đường Cong Độ Nhạy Nền",
            subtitle = "Cách độ nhạy tăng lên theo tốc độ ngón cái khi kéo bắn thường",
            oneLineVerdict = "A mượt đều mọi tốc độ · B đầm khi nhích chậm, bứt vọt khi hất nhanh.",
            optionATitle = "A · RawAccel Sync (tanh)",
            optionAShort = "Mượt đối xứng C¹",
            optionAPros = "Chuyển lực êm tuyệt đối giữa kéo chậm và kéo nhanh, không giật bậc, giữ trọn cảm giác quen tay của bản cũ v8.",
            optionAMath = "Gain = g_mid × motivity ^ tanh(γ · ln(v / v_mid))",
            optionBTitle = "B · Natural-Jump Sigmoid",
            optionBShort = "Đầm vi mô · Nhảy bậc",
            optionBPros = "Khi chỉnh tâm chậm giữ cực đầm như bám nam châm; hễ hất tay vượt ngưỡng v_mid là nhảy thẳng lên lực đỉnh tức thì.",
            optionBMath = "Gain = g_mid × [floor + Δ · (0.28·(1−e^−v) + 0.72·σ(k·(v/v_mid−1.15)))]",
            combatExample = "Bắn tầm trung địch thò đầu sau vật cản: B giữ tâm cực chắc lúc căn cổ, rồi ngay khi hất tay sẽ bật mạnh hơn A; còn A cho cảm giác vuốt đều mượt không điểm gãy.",
            whenToPickA = "Chọn A nếu bạn thích cảm giác mượt đều quen tay bản cũ v8 và hay sấy liên hoàn SMG/AR.",
            whenToPickB = "Chọn B nếu bạn hay bắn One-Tap / Shotgun muốn căn tâm chậm thật đầm rồi hất dứt khoát 1 phát lên đầu."
        ),
        FormulaDuelSpec(
            duelId = FormulaDuelId.F1_BREAK,
            title = "02 · Phá Ma Sát Ngực Viên Đạn Đầu",
            subtitle = "Thuật toán giật tâm thoát khỏi nam châm ngực ngay 0–35ms đầu cận chiến",
            oneLineVerdict = "A tung xung theo cú hất tay · B lò xo vi mô triệt tiêu khựng 0–8px đầu.",
            optionATitle = "A · Stribeck-Jerk Ballistic",
            optionAShort = "Tung xung gia tốc F1",
            optionAPros = "Bắt cú giật gia tốc ngay khung hình 0–1 để nổ xung phá ngực mạnh, cực bén khi bạn hất tay dứt khoát cự ly 2–8m.",
            optionAMath = "F1 = (1 + (jerk−1)·w_f1) × (Δy/4.2)^−0.26 + kick·e^(−x/λ)",
            optionBTitle = "B · LuGre Dynamic Bristle",
            optionBShort = "Lò xo vi mô xóa khựng",
            optionBPros = "Mô phỏng đàn hồi tiếp xúc có trạng thái z(t): nạp lực sớm ngay từ 2px đầu tiên nên xóa sạch hiện tượng khựng-giật khi mới chạm màn hình.",
            optionBMath = "ż = v − (|v|/g(v))·z  →  F_ff = σ₀·z + σ₁·ż  (xóa stick-slip 0–10px)",
            combatExample = "Áp sát địch 3m bằng MP40/M1887: nếu bạn thấy lúc mới kéo bị khựng nhẹ 1 tích tắc ở ngực rồi mới nhảy lên, hãy bật B (LuGre) để trượt thẳng lên đầu ngay từ 2px đầu!",
            whenToPickA = "Chọn A khi bạn quen hất ngón cái nhanh và mạnh để giật thẳng lên đầu viên 1.",
            whenToPickB = "Chọn B khi màn hình hơi rít hoặc bạn muốn cảm giác vừa nhích 2–6px đã trượt thoát ngực không khựng."
        ),
        FormulaDuelSpec(
            duelId = FormulaDuelId.SCOPE_OPTICAL,
            title = "03 · Bù Quang Học Ống Ngắm 2X / 4X",
            subtitle = "Phá độ nặng cố hữu của ống ngắm — bật ống lên là kéo vút đầu toàn dải",
            oneLineVerdict = "A siêu nhẹ đều toàn dải kéo thẳng · B bứt mạnh khi flick chéo đuổi địch chạy.",
            optionATitle = "A · Inverse-FOV Optical Rocket",
            optionAShort = "Bù nghịch đảo góc nhìn",
            optionAPros = "Nhân bù trực tiếp tỷ lệ thu hẹp FOV quang học xuyên suốt từ viên 1 tới viên 15 — bật 2X/4X kéo nhẹ bẫng như bắn thường.",
            optionAMath = "Gain_2X = Base × [tan(FOV_hip/2) / tan(FOV_ads/2)] × AntiCos(θ)",
            optionBTitle = "B · Monitor-Distance 178% Edge",
            optionBShort = "Đồng bộ lia chéo 178%",
            optionBPros = "Chuẩn Uniform Soldier Aiming 178%: tự tăng thêm lực nâng đầu và bám ngang X (+34%) khi kéo chéo hoặc flick nhanh theo địch chạy.",
            optionBMath = "Gain_MD = Base × (1.14 + 0.34·σ(v) + 0.16·σ(θ)) × sec(θ) · X×1.34",
            combatExample = "Bật 2X sấy địch đứng hoặc đi bộ → A cực nhẹ ngay từ cú chạm đầu. Bật 2X đuổi địch chạy ngang tốc độ cao → B kéo chéo không hề bị sụt lực hay tụt tâm sau lưng địch.",
            whenToPickA = "Chọn A nếu bạn muốn mở 2X/4X lên là kéo thẳng siêu nhẹ toàn dải từ viên đầu tới hết băng.",
            whenToPickB = "Chọn B nếu bạn hay mở 2X flick đuổi địch chạy ngang hoặc bật 4X kéo chéo tầm trung-xa."
        ),
        FormulaDuelSpec(
            duelId = FormulaDuelId.SUSTAIN_CONTROL,
            title = "04 · Giữ Đầu & Sấy Viên 2–15",
            subtitle = "Điều khiển lực trục Y sau viên đầu để vừa nhẹ tay vừa không bay qua đầu",
            oneLineVerdict = "A tự bù lực khi tay chậm lại · B tăng tốc ở thân rồi phanh khóa đúng đỉnh đầu.",
            optionATitle = "A · Inverse-Velocity Torque",
            optionAShort = "Bù lực nghịch đảo",
            optionAPros = "Ngón cái càng chậm lại giữa băng đạn thì hệ số nhân càng tự tăng bù — sấy hết 30 viên vẫn nhẹ tay không tụt xuống ngực.",
            optionAMath = "Sustain = sustain_up × (480 / max(v_ngón, 95))^0.42",
            optionBTitle = "B · Sliding Mode Nonlinear PD",
            optionBShort = "Hội tụ hữu hạn 0% lố",
            optionBPros = "Mặt trượt phi tuyến đẩy cực mạnh lúc tâm còn dưới cổ, nhưng khi chạm đúng vùng đầu sẽ tự ghìm êm để triệt tiêu vượt lố lên trời.",
            optionBMath = "s = sgn(e)·|e|^0.62 + 0.35·ė  →  Scale = 1.02 + 0.38·tanh(2.15·s)",
            combatExample = "Sấy MP40/SCAR băng dài: nếu hay bị tụt đạn xuống ngực ở viên 4–8 hãy chọn A; nếu sấy hay bị vọt quá đầu lên trời hãy chọn B để tâm tự hãm đúng vùng đầu.",
            whenToPickA = "Chọn A để giữ lực kéo cực nhẹ xuyên suốt băng đạn (chuẩn bản cũ v8).",
            whenToPickB = "Chọn B nếu bạn muốn sấy cực chắc vùng đầu với 0% vượt lố khi ghìm súng dài."
        ),
        FormulaDuelSpec(
            duelId = FormulaDuelId.SIGNAL_FILTER,
            title = "05 · Lọc Rung & Dự Báo Tín Hiệu",
            subtitle = "Cân bằng giữa độ đầm tay sạch nhiễu và triệt tiêu độ trễ cảm ứng màn hình",
            oneLineVerdict = "A êm đầm không rung tâm · B dự báo trước 6–12ms cho phản xạ nhanh nhất.",
            optionATitle = "A · 1€ Adaptive Filter (CHI 2012)",
            optionAShort = "Lọc rung thích nghi",
            optionAPros = "Chuẩn vàng lọc tín hiệu: cắt sạch rung vi mô khi ghìm tâm chậm và tự mở rộng băng thông khi kéo nhanh, không bao giờ gây rung giật.",
            optionAMath = "f_c = f_min + β·|v|  →  α = 1 / (1 + 1/(2π·f_c·Δt))",
            optionBTitle = "B · Alpha-Beta-Gamma (α-β-γ)",
            optionBShort = "Dự báo Kalman 8ms",
            optionBPros = "Ước lượng đồng thời vị trí, vận tốc và gia tốc ngón cái để dự báo trước 6–12ms — bù trực tiếp độ trễ cảm ứng/màn hình khi vẩy đầu và keo.",
            optionBMath = "x̂(t+h) = x_k + v_k·h + 0.35·a_k·h²   (h ≈ 6–12ms lookahead)",
            combatExample = "Màn hình 60Hz/90Hz hoặc lúc vẩy keo ngồi đảo chiều: B dự báo sớm cú hất và cú giật xuống ~8ms giúp cảm giác chạm dính tức thì; A giữ tâm êm tuyệt đối khi bắn xa.",
            whenToPickA = "Chọn A nếu ưu tiên đường vuốt êm mượt, không rung tâm khi ngắm tầm trung-xa.",
            whenToPickB = "Chọn B nếu muốn cảm ứng phản hồi sớm nhất thế giới cho cận chiến tốc độ cao & đặt keo nhanh."
        )
    )

    fun duelSpecFor(duelId: FormulaDuelId): FormulaDuelSpec =
        duelSpecs.first { it.duelId == duelId }

    val masterExplanations: Map<String, RichParamExplanation> = mapOf(
        "master_f1" to RichParamExplanation(
            oneLiner = "Độ bốc riêng cho Viên Đạn Đầu ở cự ly gần 2–10m — không đụng 2X và Keo.",
            plainMeaning = "Thanh này đồng bộ trọn bộ 6 khóa Phá Ngực Tầm Gần cùng break_boost, break_px, lead_gain và k_slope. Khi áp sát địch, nó tung lực đẩy cực nhanh ngay 0–35ms đầu để tâm thoát khỏi nam châm ngực trước khi viên 1 kịp chạm địch.",
            inGameFeel = "Kéo cao thì vừa chạm nút bắn hất nhẹ là viên 1 ăn thẳng đầu cự ly gần; kéo thấp thì đầm tay hơn cho lối bắn tầm trung.",
            increaseWhen = "Tăng khi áp sát 2–8m viên đầu tiên vẫn còn dính cổ hoặc ngực.",
            decreaseWhen = "Giảm khi bắn gần viên 1 hay bị bay vượt nhẹ qua đỉnh đầu.",
            formulaMath = "Đồng bộ: cr_boost_mult · cr_f1_jerk_boost · cr_snap_kick_px · break_boost · lead_gain · k_slope"
        ),
        "master_lift_sustain" to RichParamExplanation(
            oneLiner = "Độ nhẹ tổng của Bắn Thường (nền v8) từ viên 1 tới hết băng đạn — tách riêng 2X.",
            plainMeaning = "Điều khiển toàn bộ sức kéo của nền bắn thường bản cũ v8: độ nhạy nền g_mid, cầu đẩy viên 1→2 (cushion), giữ đầu (brake), lực sấy viên 2–15 (sustain) và tốc độ Macro bù kéo đều 100Hz.",
            inGameFeel = "Kéo lên giúp toàn bộ quá trình kéo tâm bắn thường và sấy MP40/UMP/AR nhẹ tay hơn đều cả dải; không hề làm lệch cài đặt Ống ngắm 2X/4X.",
            increaseWhen = "Tăng nếu cảm thấy kéo bắn thường nặng tay hoặc sấy từ viên 2 trở đi bị rớt xuống ngực.",
            decreaseWhen = "Giảm nếu mới nhích tay nhẹ mà tâm bắn thường đã bay vút lên trời.",
            formulaMath = "Đồng bộ: g_mid · cushion_gain · brake_gain · sustain_up_gain · v_mid · motivity · Macro 100Hz"
        ),
        "master_scope_ultra" to RichParamExplanation(
            oneLiner = "Độ siêu nhẹ RIÊNG BIỆT cho Ống Ngắm 2X / 4X toàn dải — 0% chạm vào bắn thường!",
            plainMeaning = "Thanh độc lập 100% điều khiển toàn bộ 8 thông số lõi của Ống Ngắm 2X/4X: lực nền 2X (10–42x), xung phá ngực F1 (+100..+420px), trần sấy viên 2+ (18–90x), bám ngang địch chạy (1.6–6.5x) và bù kéo chéo Anti-Cosine.",
            inGameFeel = "Đẩy cao thanh này giúp bạn bật 2X/4X lên là kéo nhẹ bẫng như bắn không ngắm, vút thẳng đầu từ viên đầu tới hết băng mà không làm bay tâm khi bắn thường.",
            increaseWhen = "Tăng lên 60–100% nếu bạn muốn bật 2X/4X kéo siêu nhẹ toàn dải ngay cả khi địch đứng xa hoặc chạy nhanh.",
            decreaseWhen = "Giảm xuống 25–45% nếu mở ống ngắm 4X tầm xa thấy tâm lên quá nhanh khó giữ đầu.",
            formulaMath = "Đồng bộ ĐỘC LẬP: scope_base_gain · scope_break_boost · scope_stiction_kick · scope_head_brake · scope_after_cap · scope_moving_x · scope_diag_y_comp · scope_deriv_kick"
        ),
        "master_strafe" to RichParamExplanation(
            oneLiner = "Độ bám ngang khi địch chạy cắt mặt & lực móc đáy chữ J (Shotgun / One-Tap).",
            plainMeaning = "Tự động hạ suy hao góc chéo (cone_power) xuống cực thấp để kéo chéo mạnh ngang kéo thẳng, nâng lực lia ngang X khi sấy địch chạy và tăng độ bén cho cú móc đáy chữ J.",
            inGameFeel = "Kéo cao giúp bạn kéo chéo 35–45° theo địch đang chạy ngang cực dính đầu, không bị tụt tâm phía sau lưng địch.",
            increaseWhen = "Tăng khi bắn địch đứng yên vào đầu ngọt nhưng bắn địch chạy ngang hay dính thân hoặc hụt sau lưng.",
            decreaseWhen = "Giảm khi kéo chéo bị lia ngang vượt quá trước mặt địch.",
            formulaMath = "Đồng bộ: strafe_x_boost · sustain_x_gain · gain_x · cone_power · jdrag_valley_boost · j_unhook_px"
        ),
        "master_gloo" to RichParamExplanation(
            oneLiner = "Tốc độ vẩy keo ngồi đảo chiều 0-lag, xoay cam nhanh & độ nhạy bộ lọc chạm.",
            plainMeaning = "Tách biệt 100% với kéo lên đầu: tăng lực vuốt ngược xuống đặt bom keo, rút ngắn quãng thoát sấy xuống chỉ 6–10px, tăng tốc bật ngắm nhanh Quick-Scope và mở băng thông bộ lọc 1€/α-β-γ giảm trễ chạm.",
            inGameFeel = "Kéo cao giúp bạn đang sấy lên đầu gạt ngược xuống đặt keo ngồi tức thì trong 1 nhịp mà không cần nhấc tay.",
            increaseWhen = "Tăng nếu muốn đặt keo ngồi nhanh hơn, xoay cam linh hoạt hơn và phản hồi chạm ít trễ hơn.",
            decreaseWhen = "Giảm nếu kéo keo bị quay xuống đất quá gắt hoặc muốn lọc rung tay êm hơn.",
            formulaMath = "Đồng bộ: down_boost_max · gain_y_down · gloo_reversal_mult · sustain_escape_px · cam_gain_high · euro_min_cutoff · euro_beta · Quick-Scope"
        ),
        "master_stabilizer_1500" to RichParamExplanation(
            oneLiner = "Ổn định input thuần theo nhịp giữ cò 1.5s khi bắn thường — giữ nguyên cảm giác xoay cam và 0% đụng 2X/4X.",
            plainMeaning = "Thiết kế theo hành vi thực chiến khi bắn hip-fire: đầu loạt bắn lực bám mục tiêu mạnh nhất rồi giảm tuyến tính về 0 sau 1.5 giây giữ cò liên tục. Bộ Ổn Định tách riêng hệ số khi đang bắn, hạ bớt xung nổ quá gắt ở nhịp đầu để tránh bật tâm văng ngược ngay khung hình kế tiếp, chuyển lực liên tục C¹ qua mốc 1.5s không giật bậc, và hãm trần đảo chiều để tránh khựng rồi văng mạnh.",
            inGameFeel = "Kéo mượt và đều tay hơn rõ rệt khi bắn loạt ngắn 350–650ms hoặc giữ sấy dài qua mốc 1.5s; không còn cảm giác lúc đầu bị ghì nặng rồi đột ngột bay vút lên trời.",
            increaseWhen = "Tăng hệ số vùng bắn (75–100%) nếu bạn muốn giữ tốc độ kéo cao hơn trong lúc đang bắn liên tục.",
            decreaseWhen = "Hạ hệ số vùng bắn (45–65%) và ưu tiên nhịp bắn ngắn 450ms để chống giật ngược khi chuyển nhịp giữ cò.",
            formulaMath = "t(ms) = 1 − min(ms / 1500, 1)  |  Gain_Stab = Base × firingScale × Ramp(0..120ms) × C¹(t)  |  Scope 2X/4X: Tách 100%"
        ),
        "master_root_pro" to RichParamExplanation(
            oneLiner = "5 công thức cảm ứng tầng Kernel chỉ máy Root (uid=0) chạy được — kéo siêu thẳng, ăn đầu từ 1px, không cần Trợ năng.",
            plainMeaning = "Khai thác trọn vẹn quyền truy cập /dev/input/eventX và daemon 98-auto-dpi.sh mà chế độ Không Root không thể chạm tới: Auto-Tilt xoay bù cung ngón cái 6.5° thành đường thẳng, đọc lực nhấn ABS_MT_PRESSURE kích xung viên 1, xóa touch slop xuống 1px + ép pointer_speed=7, Hành Lang Đầu khóa rung ngang và Phanh Êm chống tụt xuống ngực.",
            inGameFeel = "Vừa nhích tay 1px là tâm lên thẳng đầu theo đúng quỹ đạo tự nhiên của ngón cái, không bị lệch vai và không bị tụt xuống ngực khi giữ sấy — hoàn toàn tách khỏi Ống ngắm 2X/4X.",
            increaseWhen = "Kéo Cường độ Root lên 80–100% khi bạn muốn viên 1 bật cực nhanh theo lực ấn và khóa hành lang kéo thẳng chặt hơn.",
            decreaseWhen = "Hạ về 45–65% nếu thấy đường kéo quá gắt hoặc muốn giảm bớt lực siết ngang khi lắc tay tầm gần.",
            formulaMath = "auto_tilt=1 (6.5°) · pressure_gain=0.55 · vel_low_px=1 · opt_vel_corridor=1 · opt_soft_brake=1 · pointer_speed=7"
        )
    )

    private val paramMap: Map<String, RichParamExplanation> = mapOf(
        // === CORE SPECS ===
        "g_mid" to RichParamExplanation(
            oneLiner = "Độ nhạy nền cốt lõi cho mọi cú kéo bắn thường (chuẩn bản cũ v8: 9.60x).",
            plainMeaning = "Hệ số nhân cơ sở của trục Y trong daemon cảm ứng. Mọi công thức phía sau (phá ngực, cầu nối, đường cong tốc độ) đều nhân bắt đầu từ con số nền này.",
            inGameFeel = "Tăng g_mid làm toàn bộ cú kéo bắn thường nhẹ tay hơn đồng đều; hạ xuống làm tâm đầm và nặng tay hơn.",
            increaseWhen = "Tăng thêm 0.5–1.5x nếu bạn thấy tổng thể bắn thường hơi nặng, kéo phải dùng nhiều sức ngón cái.",
            decreaseWhen = "Hạ xuống 7.5–9.0x nếu mới nhích tay tâm đã vọt quá đỉnh đầu.",
            formulaMath = "Base(v) = g_mid × ScaleCurve(v / v_mid)"
        ),
        "break_boost" to RichParamExplanation(
            oneLiner = "Lực cộng thêm ở viên đạn đầu để tách tâm rời khỏi ngực (v8: 1.85x).",
            plainMeaning = "Hệ số nhân cộng dồn trong quãng đầu tiên break_px giúp tâm đủ mạnh thắng lực hút nam châm ngực ở viên đạn số 1.",
            inGameFeel = "Cao hơn tạo cảm giác 'bật' tâm lên đầu nhanh và gắt ngay lúc bắt đầu vuốt; thấp hơn cho cú lên đầu từ tốn hơn.",
            increaseWhen = "Tăng khi viên đầu hay dính ngực hoặc cổ ở cự ly gần và trung bình.",
            decreaseWhen = "Giảm khi kéo phát đầu tiên bị giật vọt qua đầu quá mạnh.",
            formulaMath = "Gain_Pha1 = Base × (1 + break_boost) × Lead × Punch"
        ),
        "brake_gain" to RichParamExplanation(
            oneLiner = "Lực duy trì khi tâm đi qua vùng đầu, chống khựng tay sau viên 1 (v8: 17.50x).",
            plainMeaning = "Quyết định độ nhẹ ở pha chuyển tiếp từ đầu viên 1 sang vùng giữ đầu. Trong bản v8, mức 17.5x giúp tâm không bị hãm khựng đột ngột.",
            inGameFeel = "Cao giúp tâm trượt lên đầu mượt không có cảm giác chạm tường cứng; thấp sẽ tạo lực phanh ghìm đầu mạnh hơn.",
            increaseWhen = "Tăng nếu thấy tâm lên tới cổ/cằm rồi bỗng bị khựng nặng không lên nổi trán.",
            decreaseWhen = "Giảm nếu tâm dễ trượt quá đỉnh đầu khi bạn kéo dài tay.",
            formulaMath = "Pha 2b: Gain = max(Base, brake_gain × 1.22)"
        ),
        "sustain_up_gain" to RichParamExplanation(
            oneLiner = "Lực kéo chính cho chuỗi viên 2–15 khi sấy liên hoàn (v8: 26.00x).",
            plainMeaning = "Hệ số khuếch đại trục Y sau khi đã vượt qua viên 1, kết hợp với Bù Nghịch Đảo hoặc Sliding-PD để giữ tâm luôn nhẹ suốt cả băng đạn.",
            inGameFeel = "Càng cao thì sấy MP40/UMP/SCAR từ viên 2 trở đi càng nhẹ bẫng, chỉ cần giữ tay nhích rất nhẹ vẫn giữ được đầu.",
            increaseWhen = "Tăng khi bắn viên 1 vào đầu nhưng từ viên 2–5 tâm bị tụt dần xuống ngực.",
            decreaseWhen = "Giảm khi sấy dài bị đẩy tâm trôi cao quá đầu địch.",
            formulaMath = "Pha 3: Gain = sustain_up_gain × InvVel_hoặc_SlidingPD"
        ),
        "cam_gain_high" to RichParamExplanation(
            oneLiner = "Độ nhạy xoay góc nhìn 360° ngoài vùng nút bắn (v8: 2.60x).",
            plainMeaning = "Chỉ áp dụng khi bạn chạm xoay màn hình ở bên ngoài vòng tròn Nút Bắn, hoàn toàn không ảnh hưởng tới thao tác kéo tâm bắn.",
            inGameFeel = "Cao giúp xoay lưng kiểm tra địch, xoay 180° đặt keo cực nhanh; thấp giúp lia cam quan sát đỡ chóng mặt.",
            increaseWhen = "Tăng nếu xoay camera tìm địch hoặc quay lưng chạy bị chậm.",
            decreaseWhen = "Giảm nếu xoay màn hình ngoài giao tranh bị quá nhanh khó kiểm soát.",
            formulaMath = "Ngoài FireZone (v > cam_v_mid): Gain_Cam → cam_gain_high"
        ),
        "down_boost_max" to RichParamExplanation(
            oneLiner = "Trần lực vuốt xuống đặt bom keo siêu tốc — 0% ảnh hưởng kéo đầu (v8: 24.00x).",
            plainMeaning = "Hệ số cực đại dành riêng cho chiều kéo đi xuống (dy > 0) để đặt bom keo ngồi sát chân trong chớp mắt.",
            inGameFeel = "Càng cao thì cú vẩy tay xuống đặt keo càng ngắn và nhanh, tạo cảm giác đặt keo một chạm siêu mượt.",
            increaseWhen = "Tăng khi kéo xuống đặt bom keo vẫn cảm thấy hơi nặng hoặc phải vuốt quãng dài.",
            decreaseWhen = "Giảm nếu kéo xuống đặt keo bị quay quá nhanh xuống chân.",
            formulaMath = "Vuốt xuống: Gain_Down = down_boost_max × (0.85 + 0.15·v_norm)"
        ),

        // === STRAFE & GLOO REVERSAL ===
        "strafe_x_boost" to RichParamExplanation(
            oneLiner = "Độ bám ngang trục X khi kéo chéo đuổi địch đang chạy (v8: 3.80x).",
            plainMeaning = "Tự động mở rộng tốc độ lia ngang khi góc vuốt lệch khỏi trục thẳng đứng >9°, giúp tâm bắt kịp tốc độ chạy ngang của địch.",
            inGameFeel = "Cao giúp kéo chéo cực thoáng tay theo hướng địch chạy; thấp giữ đường kéo thẳng hơn.",
            increaseWhen = "Tăng nếu kéo chéo đuổi địch chạy ngang bị chậm, đạn bay sau lưng địch.",
            decreaseWhen = "Giảm nếu kéo chéo bị lia ngang vượt quá phía trước mặt địch.",
            formulaMath = "Góc > 9°: Target_X = max(strafe_x_boost, sustain_x_gain) × ArcLead"
        ),
        "gloo_reversal_mult" to RichParamExplanation(
            oneLiner = "Hệ số nhân tức thì khi đang sấy đầu mà gạt ngược xuống đặt keo (v8: 4.20x).",
            plainMeaning = "Kích hoạt ngay ở khung hình đầu tiên bạn đảo chiều ngón cái từ kéo lên sang kéo xuống mà không cần nhấc tay khỏi màn hình.",
            inGameFeel = "Tạo cú bẻ tâm xuống đặt keo tức thì không có cảm giác bị lực kéo đầu ghì lại.",
            increaseWhen = "Tăng khi đang bắn xong kéo ngược đặt keo liền tay vẫn thấy hơi khựng.",
            decreaseWhen = "Giảm nếu cú đảo chiều xuống đặt keo quá nhạy làm tụt góc nhìn nhanh.",
            formulaMath = "Đảo chiều 0-lag: Gain_Rev = down_boost_max × gloo_reversal_mult"
        ),

        // === CLOSE RANGE F1 SPECS ===
        "cr_boost_mult" to RichParamExplanation(
            oneLiner = "Độ bứt tổng cho pha kéo đầu tầm gần 2–10m (v8: 2.25x).",
            plainMeaning = "Nhân tăng cường lực kéo trong quãng cận chiến 0–68px khi ngón cái hất nhanh vượt ngưỡng tốc độ tầm gần.",
            inGameFeel = "Làm cú hất cận chiến bén và gọn hơn hẳn mà không ảnh hưởng tới bắn tầm xa hay bật 2X.",
            increaseWhen = "Tăng khi giao tranh sát người địch vẫn dính ngực nhiều.",
            decreaseWhen = "Giảm khi hất cận chiến bị bay qua đầu địch.",
            formulaMath = "CR_Mult = (1 + (cr_boost_mult − 1) × 0.80 × w_cr) × F1_Mult"
        ),
        "cr_f1_jerk_boost" to RichParamExplanation(
            oneLiner = "Lực giật phá ngực tức thì ngay 0–35ms đầu trước khi viên 1 rời nòng (v8: 1.58x).",
            plainMeaning = "Phát hiện gia tốc khởi kéo ở 1–2 khung hình đầu tiên (hoặc ứng suất lò xo LuGre) để phá ma sát dính ngực ngay viên đạn số 1.",
            inGameFeel = "Cảm giác vừa chạm hất là tâm bật lên thẳng đầu ngay viên đầu tiên ở cự ly gần.",
            increaseWhen = "Tăng nếu viên 1 bắn gần toàn vàng ngực, phải tới viên 2–3 mới đỏ đầu.",
            decreaseWhen = "Giảm nếu cú giật viên 1 quá mạnh gây nhảy tâm lên trời.",
            formulaMath = "F1_Mult = 1 + (cr_f1_jerk_boost − 1) × 0.68 × w_f1"
        ),
        "cr_snap_kick_px" to RichParamExplanation(
            oneLiner = "Xung cộng thêm trực tiếp (px) giúp tâm rời ngực ngay lập tức (v8: +44px).",
            plainMeaning = "Cộng thêm một lượng dịch chuyển đầu ra tức thì giảm dần theo hàm mũ trong 25ms đầu tiên của pha kéo tầm gần.",
            inGameFeel = "Giống như một cú 'đẩy vai' giúp tâm nhảy qua vùng cổ ngay tích tắc đầu tiên rồi trả về tốc độ bình thường.",
            increaseWhen = "Tăng lên 60–90px khi bắn M1887/MP40 tầm siêu gần 2–5m viên 1 còn kẹt ở ngực.",
            decreaseWhen = "Hạ về 20–35px nếu thấy tâm giật lên quá cao ngay khi mới kéo.",
            formulaMath = "Kick(x) = cr_snap_kick_px × w_f1 × exp(−x / (0.34·cr_punch_px))"
        ),
        "cr_punch_px" to RichParamExplanation(
            oneLiner = "Độ dài quãng kéo áp dụng lực Tầm Gần trước khi bàn giao sang sấy (v8: 68px).",
            plainMeaning = "Định nghĩa cửa sổ quãng đường (tính bằng px ngón tay) mà lực Tầm Gần hoạt động, sau đó dùng hàm smoothstep nhả êm về lực sấy viên 2.",
            inGameFeel = "Quãng dài giữ lực bứt tầm gần lâu hơn; quãng ngắn giúp chuyển sang ghìm đầu nhanh hơn.",
            increaseWhen = "Tăng lên 76–95px nếu bạn quen kéo tay dài khi bắn cận chiến.",
            decreaseWhen = "Giảm xuống 50–60px nếu bạn kéo rất ngắn và gọn.",
            formulaMath = "w_dist = 1 − smoothstep(0.45·cr_punch_px, cr_punch_px, x)"
        ),
        "cr_vel_min_pxs" to RichParamExplanation(
            oneLiner = "Cổng tách tầm xa/gần: vuốt nhanh hơn mức này mới mở lực Tầm Gần (v8: 240 px/s).",
            plainMeaning = "Ngưỡng tốc độ ngón cái giúp hệ thống tự phân biệt bắn xa (vuốt chậm → TẮT Tầm Gần 100%) với bắn gần (hất nhanh → BẬT ngay).",
            inGameFeel = "Đặt thấp thì nhích nhẹ đã mở lực Tầm Gần; đặt cao thì chỉ khi hất tay thật nhanh mới kích hoạt.",
            increaseWhen = "Tăng lên 280–360 px/s nếu bắn tầm trung kéo vừa tay mà vẫn bị kích hoạt Tầm Gần quá mạnh.",
            decreaseWhen = "Hạ xuống 160–210 px/s nếu tay bạn hất nhẹ mà muốn Viên 1 vẫn mở lực phá ngực ngay.",
            formulaMath = "w_vel = smoothstep(0.80·vel_min, 1.45·vel_min, v_y)"
        ),
        "cr_settle_damp" to RichParamExplanation(
            oneLiner = "Độ hãm êm cuối quãng Tầm Gần giúp tâm đậu gọn đỉnh đầu (v8: 0.90x).",
            plainMeaning = "Nhân nhẹ một lớp giảm chấn ngay sau khi tâm kết thúc quãng phá ngực để triệt tiêu đà vọt qua đỉnh đầu.",
            inGameFeel = "0.88–0.92 giữ cảm giác nhẹ nhưng có điểm dừng êm ở đầu; 1.00 tắt hoàn toàn hãm cuối quãng.",
            increaseWhen = "Tăng gần 0.96–1.00 nếu muốn tâm trượt tự do lên cao nữa không hãm.",
            decreaseWhen = "Hạ về 0.80–0.86 nếu bắn gần tâm hay vọt lố qua đỉnh đầu.",
            formulaMath = "Settle = 1 − (1 − cr_settle_damp) × Window(0.78..1.45·punch_px)"
        ),

        // === ULTRA-LIGHT FULL-RANGE SCOPE 2X/4X SPECS ===
        "scope_base_gain" to RichParamExplanation(
            oneLiner = "Độ nhạy nền cực cao riêng cho Ống Ngắm 2X/4X (mặc định siêu nhẹ: 22.0x).",
            plainMeaning = "Thông số quan trọng nhất của Ống Ngắm: bù trực tiếp độ nặng cố hữu khi Free Fire thu hẹp góc nhìn 2X/4X, đẩy toàn dải ngắm lên nhẹ tênh.",
            inGameFeel = "Càng cao thì ngay khoảnh khắc bật ống 2X/4X lên kéo tâm càng nhẹ bẫng, không cần rướn ngón cái.",
            increaseWhen = "Tăng lên 26–42x nếu bật 2X/4X kéo vẫn còn thấy nặng tay.",
            decreaseWhen = "Hạ xuống 14–18x nếu ngắm 4X tầm xa thấy tâm lên quá nhanh.",
            formulaMath = "Scope_Torque = scope_base_gain × OpticalMult × (Break / Hold)"
        ),
        "scope_break_boost" to RichParamExplanation(
            oneLiner = "Hệ số bứt phá ngực viên đầu khi mở ống ngắm 2X/4X (mặc định: 5.40x).",
            plainMeaning = "Nhân thêm xung phá lực hút ngực ở nhịp 1 khi bật 2X/4X để viên đạn đầu tiên tách ngực vút thẳng lên đầu.",
            inGameFeel = "Cao giúp bật ngắm nhích nhẹ là đầu nổ đỏ ngay viên 1; thấp cho nhịp lên đầu êm hơn ở tầm rất xa.",
            increaseWhen = "Tăng lên 6.0–9.0x nếu bật 2X bắn viên đầu vẫn hay dính ngực.",
            decreaseWhen = "Giảm xuống 3.5–4.5x nếu mở 2X nhích nhẹ đã bay vượt đỉnh đầu.",
            formulaMath = "Climb_2X = scope_base_gain × scope_break_boost × 0.62 × SubLinear"
        ),
        "scope_stiction_kick" to RichParamExplanation(
            oneLiner = "Xung đạn đạo cộng thẳng (+260px) xả trong 0–20ms đầu khi mở 2X/4X.",
            plainMeaning = "Tung ra 75% năng lượng đẩy ngay trong 2–3 khung hình đầu tiên lúc bật ống ngắm để đánh sập ma sát tĩnh siêu nặng của 2X/4X.",
            inGameFeel = "Tạo cảm giác 'bật ống là vút đầu' tức thì dù ngón cái chỉ mới nhích vài milimet.",
            increaseWhen = "Tăng lên 300–420px nếu bật 2X kéo chậm vẫn thấy tâm kẹt ở ngực ở nhịp đầu.",
            decreaseWhen = "Hạ xuống 140–200px nếu mở 4X tầm xa bị giật quá cao khỏi đầu địch.",
            formulaMath = "Kick_2X(x) = scope_stiction_kick × exp(−x / (0.28·scope_break_px))"
        ),
        "scope_head_brake" to RichParamExplanation(
            oneLiner = "Tỷ lệ giữ độ nhẹ cho viên 2–15 khi bật 2X/4X (mặc định siêu nhẹ: 2.25x).",
            plainMeaning = "Thay vì bóp phanh nặng như kiểu cũ, mức 2.25x giữ lực kéo viên 2 trở đi luôn nhẹ toàn dải khi sấy ống ngắm.",
            inGameFeel = "Cao giúp sấy nguyên băng 2X/4X nhẹ tênh từ viên đầu tới viên cuối; thấp giúp ghìm đầu chậm chắc hơn.",
            increaseWhen = "Tăng lên 2.6–3.6x nếu bật 2X viên 1 lên đầu nhưng từ viên 2 kéo lại thấy nặng.",
            decreaseWhen = "Hạ xuống 1.4–1.8x nếu sấy 2X dài bị vọt lên trời.",
            formulaMath = "Hold_2X = min(scope_base_gain × scope_head_brake × Optical, scope_after_cap)"
        ),
        "scope_after_cap" to RichParamExplanation(
            oneLiner = "Trần lực sấy viên 2+ của Ống Ngắm 2X/4X (mặc định siêu nhẹ: 48.0x).",
            plainMeaning = "Giới hạn tối đa của lực kéo sau khi tâm đã vượt qua quãng đầu của ống ngắm — mở rộng tới 48–90x đảm bảo siêu nhẹ toàn dải.",
            inGameFeel = "Trần càng cao thì càng không bao giờ có cảm giác bị bóp nặng khi giữ sấy 2X/4X.",
            increaseWhen = "Tăng lên 60–90x khi bạn đã tăng scope_base_gain và muốn sấy 2X siêu nhẹ hết băng.",
            decreaseWhen = "Giảm xuống 24–36x nếu muốn giới hạn độ nhạy ở nhịp sấy dài tầm xa.",
            formulaMath = "Gain_2X_After ≤ scope_after_cap × OpticalMult"
        ),
        "scope_break_px" to RichParamExplanation(
            oneLiner = "Quãng kéo tay cho nhịp phá ngực 2X/4X (mặc định: 72px).",
            plainMeaning = "Độ dài quãng vuốt (px) duy trì xung phá ngực nhịp 1 trước khi chuyển mượt theo đường Sigmoid sang nhịp giữ/sấy đầu.",
            inGameFeel = "Dài hơn (80–100px) giữ cú kéo đầu bốc lâu hơn cho tầm gần; ngắn hơn (50–60px) hạ vào đầu sớm cho tầm xa.",
            increaseWhen = "Tăng khi bắn 2X tầm gần-trung cần kéo quãng dài hơn mới chạm đỉnh đầu.",
            decreaseWhen = "Giảm khi bắn 4X tầm xa muốn tâm sớm hạ êm vào đầu.",
            formulaMath = "u_travel = x / scope_break_px  →  Sigmoid(5.2·(u − 0.92))"
        ),
        "scope_sublinear_exp" to RichParamExplanation(
            oneLiner = "Độ khuếch đại cho cú nhích siêu nhỏ 1–4px khi mở ống ngắm (mặc định: 0.54).",
            plainMeaning = "Lũy thừa dưới tuyến tính |Δy|^p: số càng nhỏ (0.48–0.58) thì những cú nhích tay cực nhỏ đầu tiên càng được phóng đại mạnh hơn.",
            inGameFeel = "Giúp chỉ cần nhích nhẹ ngón cái là ống ngắm 2X/4X đã thoát khỏi ma sát dính ngực ngay lập tức.",
            increaseWhen = "Tăng về 0.70–0.85 nếu thấy chỉ chạm nhẹ tay vào nút bắn lúc mở ngắm đã bị nhảy tâm.",
            decreaseWhen = "Hạ về 0.46–0.52 nếu muốn cú nhích 1–3px đầu tiên nhạy bén tối đa.",
            formulaMath = "SubLinear = (Δy / 4.2)^(scope_sublinear_exp − 1)"
        ),
        "scope_deriv_kick" to RichParamExplanation(
            oneLiner = "Lực dự báo gia tốc 35ms đầu khi vừa bật ống ngắm (mặc định: 2.10).",
            plainMeaning = "Cộng thêm lực tỉ lệ với độ tăng tốc tức thời của ngón cái trong 38ms đầu tiên để xóa độ trễ khởi động khi mở 2X/4X.",
            inGameFeel = "Cao hơn làm cú kéo đầu khi mở ngắm phản ứng tức thì không có cảm giác bị trễ nửa nhịp.",
            increaseWhen = "Tăng lên 2.5–3.8 nếu thấy bật 2X hất nhanh vẫn hơi chậm nhịp đầu.",
            decreaseWhen = "Hạ xuống 0.8–1.4 nếu thấy pha bật đầu 2X hơi quá gắt.",
            formulaMath = "Deriv_2X = scope_deriv_kick × clamp((Δy_t − Δy_{t-1}) / 3.0)"
        ),
        "scope_head_budget_px" to RichParamExplanation(
            oneLiner = "Tổng quãng đầu ra từ ngực lên đỉnh đầu khi bật 2X/4X (mặc định: 780px).",
            plainMeaning = "Bộ tích phân đo tổng quãng đường tâm đã leo lên để biết chính xác lúc nào tâm đã tới đầu rồi chuyển êm sang pha sấy giữ đầu.",
            inGameFeel = "Càng lớn thì xung phá ngực càng đẩy cao lâu hơn; nhỏ hơn giúp phanh sớm hơn cho tầm xa.",
            increaseWhen = "Tăng lên 850–1050px nếu mở 2X bắn tầm gần tâm chưa kịp tới trán đã chuyển pha.",
            decreaseWhen = "Giảm xuống 550–680px nếu mở 4X tầm xa tâm leo vượt qua đầu địch.",
            formulaMath = "u_budget = ∫(dy_out) / scope_head_budget_px"
        ),
        "scope_x_rail" to RichParamExplanation(
            oneLiner = "Khóa nhẹ rung trái/phải khi kéo thẳng đứng 2X (<9°, mặc định: 0.62x).",
            plainMeaning = "Chỉ hoạt động khi bạn vuốt thẳng đứng bắn địch đứng yên; ngay khi bạn nghiêng tay >8° đuổi địch chạy nó tự động mở khóa 100%.",
            inGameFeel = "Giúp đường kéo thẳng lên đầu khi mở 2X/4X không bị lệch sang vai trái hoặc vai phải.",
            increaseWhen = "Tăng lên 0.75–0.90 nếu muốn trục ngang linh hoạt hơn ngay cả khi kéo gần thẳng.",
            decreaseWhen = "Giảm xuống 0.40–0.55 nếu kéo thẳng 2X hay bị run tay lệch ngang khỏi đầu.",
            formulaMath = "Góc ≤ 8° & v_x < 120: Gain_X = scope_x_rail"
        ),
        "scope_moving_x" to RichParamExplanation(
            oneLiner = "Tốc độ lia ngang đuổi địch chạy khi bật 2X/4X (mặc định siêu nhẹ: 3.60x).",
            plainMeaning = "Nhân tăng lực bám ngang trục X tách rời khỏi ngân sách trục Y, giúp bạn vừa kéo đầu vừa lia đuổi địch chạy ngang cực mượt khi mở ngắm.",
            inGameFeel = "Càng cao thì mở 2X xoay ngang đuổi địch đang chạy càng nhẹ, không còn cảm giác kéo mãi không kịp.",
            increaseWhen = "Tăng lên 4.2–6.5x nếu mở 2X đuổi địch chạy ngang vẫn bị tụt tâm phía sau.",
            decreaseWhen = "Giảm xuống 2.2–3.0x nếu mở 2X lia ngang bị vọt quá trước mặt địch.",
            formulaMath = "Góc > 8°: Gain_X = scope_base_gain × 0.36 × scope_moving_x × ArcLead"
        ),
        "scope_diag_y_comp" to RichParamExplanation(
            oneLiner = "Bù chống tụt lực lên đầu khi kéo chéo 2X/4X (mặc định: 0.90 = bù 90%).",
            plainMeaning = "Khi kéo chéo góc θ, thành phần dọc bị giảm theo cos(θ). Thông số này nhân ngược (1/cos θ)^p để kéo chéo vẫn lên đầu mạnh ngang kéo thẳng.",
            inGameFeel = "Giúp kéo chéo 35–50° theo địch đang chạy lúc bật 2X vẫn nổ đỏ đầu ngon lành thay vì dính vai.",
            increaseWhen = "Tăng lên 0.94–1.00 nếu kéo chéo 2X bị tụt tâm xuống ngực/vai địch.",
            decreaseWhen = "Hạ xuống 0.65–0.80 nếu kéo chéo 2X bị vọt cao quá đầu.",
            formulaMath = "Diag_Lift = (1 / cos θ)^scope_diag_y_comp"
        ),

        // === DAEMON CRITICAL SPECS ===
        "gain_y_max" to RichParamExplanation(
            oneLiner = "Trần lực trục Y tổng của daemon Root (chuẩn v8: 48.0x).",
            plainMeaning = "Mức giới hạn tối đa cuối cùng của trục Y trong /data/adb/auto_touch_accel để bảo vệ không bị tràn số mà vẫn đủ chỗ cho F1 & Sấy.",
            inGameFeel = "Đặt đủ cao (48x+) thì mọi công thức bên trong bung hết sức thật; đặt quá thấp sẽ bị cụt lực kéo.",
            increaseWhen = "Tăng lên 65–100x nếu bạn đẩy g_mid hoặc sustain_up_gain lên rất cao.",
            decreaseWhen = "Hạ xuống 28–40x nếu muốn khóa trần an toàn không bao giờ vượt lực quá lớn.",
            formulaMath = "Daemon Output Y ≤ gain_y_max"
        ),
        "break_px" to RichParamExplanation(
            oneLiner = "Quãng kéo giữ lực viên 1 trong daemon (chuẩn v8: 50px).",
            plainMeaning = "Chiều dài tính theo pixel ngón tay mà pha Phá Ngực (break_boost) duy trì trước khi chuyển sang pha Cầu Đẩy (cushion_gain).",
            inGameFeel = "Ngắn (36–46px) bốc gọn rồi vào sấy sớm; dài (56–72px) giữ cú bật đầu lâu hơn.",
            increaseWhen = "Tăng nếu tầm gần viên 1 chưa kịp lên tới trán đã mất lực break_boost.",
            decreaseWhen = "Giảm nếu kéo nhẹ mà tâm bị đẩy lên cao quá lâu.",
            formulaMath = "Pha 1 áp dụng khi travel_y < break_px"
        ),
        "lead_gain" to RichParamExplanation(
            oneLiner = "Bù pha khởi kéo sớm cho những miligiây đầu tiên (chuẩn v8: 2.20x).",
            plainMeaning = "Bộ bù Lead (vi phân sớm) tăng thêm lực tức thì ngay khi tốc độ kéo bắt đầu tăng để loại bỏ cảm giác nặng ở tick chạm đầu.",
            inGameFeel = "Càng cao thì đầu cú vuốt càng 'bắt tay' nhạy và sắc nét ngay lập tức.",
            increaseWhen = "Tăng lên 2.6–3.6x nếu cảm thấy lúc mới đặt tay kéo bị chậm nửa nhịp.",
            decreaseWhen = "Hạ xuống 1.2–1.8x nếu đầu cú kéo quá gắt gây giật tâm.",
            formulaMath = "LeadMult = 1 + lead_gain × (0.20 ở F1 | 0.09 sau F1)"
        ),
        "cushion_gain" to RichParamExplanation(
            oneLiner = "Cầu đẩy phá tường nặng giữa viên 1 và viên 2 (chuẩn v8: 18.50x).",
            plainMeaning = "Nối liền giữa pha Phá Ngực (break_px) và pha Sấy (sustain). Đặt cao 18.5x giúp tâm chuyển tiếp siêu êm không bao giờ bị hẫng tụt xuống ngực.",
            inGameFeel = "Cảm giác chuyển từ viên 1 sang viên 2 trơn tru như một đường thẳng, không có điểm khựng.",
            increaseWhen = "Tăng lên 22–30x nếu viên 1 lên đầu nhưng viên 2 bị khựng nặng rớt xuống cổ.",
            decreaseWhen = "Giảm xuống 12–15x nếu giai đoạn chuyển viên 1→2 đẩy hơi mạnh quá đầu.",
            formulaMath = "Pha 2a (break_px..cushion_px): Gain = max(Base, cushion_gain × 1.25)"
        ),
        "sustain_delay_s" to RichParamExplanation(
            oneLiner = "Độ trễ mở tầng sấy viên 2+ (chuẩn v8: 0.02s = 20ms).",
            plainMeaning = "Sau khi kéo được khoảng thời gian này (tính bằng giây), daemon lập tức kích hoạt tầng sấy sustain_up_gain giữ tâm nhẹ suốt băng đạn.",
            inGameFeel = "0.01–0.02s mở cực sớm cho MP40/UMP; 0.04–0.08s giữ nhịp viên 1 lâu hơn cho súng Tap.",
            increaseWhen = "Tăng lên 0.04–0.06s nếu bắn súng Tap (Woodpecker/Lục Bạc) muốn tách rõ nhịp viên 1.",
            decreaseWhen = "Hạ về 0.01–0.02s khi sấy SMG/AR để viên 2 nhẹ tay ngay lập tức.",
            formulaMath = "Sustain kích hoạt khi elapsed_s ≥ sustain_delay_s"
        ),
        "sustain_up_clamp" to RichParamExplanation(
            oneLiner = "Trần lực sấy viên 2–15 trong daemon Root (chuẩn v8: 26.00x).",
            plainMeaning = "Mức trần cho tầng sấy lên trong auto_touch_accel. Nên để bằng hoặc cao hơn sustain_up_gain để daemon không bóp cụt lực sấy.",
            inGameFeel = "Giữ cho lực sấy viên 2–15 luôn bung đúng công suất bạn đã chỉnh.",
            increaseWhen = "Tăng đồng bộ với sustain_up_gain khi muốn sấy băng dài nhẹ hơn nữa.",
            decreaseWhen = "Hạ xuống khi muốn kìm tốc độ đẩy đầu lúc sấy băng dài.",
            formulaMath = "Sustain_Out = min(Sustain_Raw, sustain_up_clamp × 1.65)"
        ),
        "cone_power" to RichParamExplanation(
            oneLiner = "Độ suy hao lực khi kéo chéo — số càng NHỎ kéo chéo càng mạnh (v8: 0.14).",
            plainMeaning = "Số mũ của cos(góc kéo). Nếu cone_power = 1.0, kéo chéo 45° mất 30% lực lên đầu; hạ về 0.14 giúp giữ gần 96% lực lên đầu khi kéo chéo!",
            inGameFeel = "Số nhỏ giúp kéo chéo đuổi địch chạy ngang lên đầu dễ ngang kéo thẳng.",
            increaseWhen = "Tăng lên 0.30–0.60 chỉ khi bạn muốn kéo chéo bị giảm lực để tránh lệch tâm.",
            decreaseWhen = "Hạ xuống 0.08–0.14 để kéo chéo theo địch chạy không bao giờ bị tụt lực lên đầu.",
            formulaMath = "ConeFactor = cos(θ)^cone_power"
        ),
        "sustain_x_gain" to RichParamExplanation(
            oneLiner = "Lực lia ngang trục X khi đang giữ sấy địch chạy (chuẩn v8: 4.00x).",
            plainMeaning = "Tốc độ lia trái/phải của tâm trong lúc bạn đang giữ nút bắn sấy liên hoàn theo mục tiêu đang chạy ngang.",
            inGameFeel = "Cao giúp xoay tâm bám theo đầu địch chạy ngang trong khi sấy cực nhẹ và dính.",
            increaseWhen = "Tăng lên 4.5–6.5x nếu đang sấy mà địch chạy ngang tâm bám không kịp.",
            decreaseWhen = "Giảm xuống 2.5–3.5x nếu đang sấy tâm bị rung lắc ngang quá mạnh.",
            formulaMath = "Sấy chéo: Gain_X → max(strafe_x_boost, sustain_x_gain)"
        ),
        "sustain_down_damp" to RichParamExplanation(
            oneLiner = "Khóa chống tụt tâm ngược xuống ngực lúc sấy (chuẩn v8: 0.34).",
            plainMeaning = "Hãm các rung động nhỏ đi xuống (<10px) khi đang giữ đầu, nhưng nếu bạn kéo mạnh xuống >10px đặt keo thì lập tức thoát ra bình thường.",
            inGameFeel = "Mức 0.30–0.36 giữ tâm đứng yên rất gọn trên đầu mà không cản trở cú đặt keo ngồi.",
            increaseWhen = "Tăng lên 0.45–0.65 nếu bạn hay chủ động ghìm tâm xuống khi sấy súng giật mạnh.",
            decreaseWhen = "Hạ về 0.25–0.34 nếu tay hay rung nhẹ xuống làm đạn rớt cổ/ngực.",
            formulaMath = "Rung xuống < sustain_escape_px: dy_out = dy × sustain_down_damp"
        ),
        "gain_y_down" to RichParamExplanation(
            oneLiner = "Độ nhạy nền cho chiều kéo xuống đặt bom keo (chuẩn v8: 15.50x).",
            plainMeaning = "Hệ số nhân cơ sở chỉ áp dụng cho hướng vuốt đi xuống trong daemon Root, hoàn toàn độc lập với lực kéo đầu đi lên.",
            inGameFeel = "Càng cao thì cú kéo xuống đặt keo càng nhẹ và nhanh.",
            increaseWhen = "Tăng lên 18–28x nếu muốn vẩy keo ngồi xuống đất nhanh hơn nữa.",
            decreaseWhen = "Giảm xuống 10–13x nếu thấy đặt keo bị quay quá nhanh xuống dưới chân.",
            formulaMath = "Vuốt xuống nền: dy_out = dy × gain_y_down"
        ),
        "j_unhook_px" to RichParamExplanation(
            oneLiner = "Độ nhạy nhận diện đáy chữ J cho Shotgun / One-Tap (chuẩn v8: 9px).",
            plainMeaning = "Khi bạn nhúng tay xuống tối thiểu số pixel này rồi móc ngược lên, hệ thống hiểu là kéo chữ J (dời mốc lên đầu) thay vì đặt bom keo.",
            inGameFeel = "6–10px nhận móc chữ J cực nhạy và tự nhiên cho M1887/M1014; đặt 0 sẽ tắt nhận J-Drag.",
            increaseWhen = "Tăng lên 12–16px nếu hay bị nhận nhầm J-Drag lúc định đặt keo.",
            decreaseWhen = "Hạ xuống 6–8px để chỉ cần nhúng nhẹ là kích hoạt bứt chữ J.",
            formulaMath = "Valley ≥ j_unhook_px → Dời mốc kéo về đáy chữ J"
        ),

        // === CUSTOM MODULE SPECS ===
        "sync_speed" to RichParamExplanation(
            oneLiner = "Ngưỡng tốc độ điểm giữa v_mid của đường cong nền (chuẩn v8: 65 px/s).",
            plainMeaning = "Tốc độ chuyển tầng giữa vùng chậm và vùng nhanh của cả công thức A (Sync tanh) lẫn công thức B (Natural-Jump).",
            inGameFeel = "Đặt thấp (45–75 px/s) giúp kéo nhẹ tay đã sớm vào lực cao; đặt cao (150–400 px/s) giữ vùng căn chậm rộng hơn.",
            increaseWhen = "Tăng lên 100–250 px/s nếu muốn kéo chậm thật đầm và chỉ khi hất nhanh mới tăng lực.",
            decreaseWhen = "Hạ xuống 40–65 px/s để kéo nhẹ tay vẫn bung độ nhạy nhanh chóng.",
            formulaMath = "v_norm = v_ngón / sync_speed (v_mid)"
        ),
        "sync_motivity" to RichParamExplanation(
            oneLiner = "Biên độ chênh lệch lực giữa kéo chậm và kéo nhanh (chuẩn v8: 2.40x).",
            plainMeaning = "Quyết định độ dốc tăng lực tối đa của đường cong nền khi bạn tăng tốc độ ngón cái.",
            inGameFeel = "Cao hơn tạo sự tương phản mạnh giữa căn tâm chậm (đầm) và hất đầu nhanh (siêu bốc).",
            increaseWhen = "Tăng lên 2.6–3.4x nếu muốn cú hất nhanh mạnh vượt trội hơn hẳn lúc kéo chậm.",
            decreaseWhen = "Giảm xuống 1.6–2.1x nếu muốn độ nhạy đều phẳng hơn ở mọi tốc độ tay.",
            formulaMath = "SyncScale ∈ [1/motivity .. motivity]"
        ),
        "sync_smooth" to RichParamExplanation(
            oneLiner = "Độ mượt đường chuyển tầng của Sync tanh & Nat-Jump (chuẩn v8: 0.28).",
            plainMeaning = "Kiểm soát độ gắt của khúc chuyển tốc độ: số nhỏ thì bước chuyển sắc và nhanh; số lớn thì chuyển mềm dài.",
            inGameFeel = "0.24–0.32 cho cảm giác bén gọn đúng chuẩn RawAccel Pro; >0.50 làm đường cong rất mềm.",
            increaseWhen = "Tăng lên 0.35–0.55 nếu thấy chuyển tốc độ hơi đột ngột.",
            decreaseWhen = "Hạ xuống 0.18–0.25 để cảm giác chuyển tầng sắc và phản hồi nhanh hơn.",
            formulaMath = "γ = 0.5 / sync_smooth"
        ),
        "head_lock_strength" to RichParamExplanation(
            oneLiner = "Cường độ phanh mềm giữ tâm tại vùng đầu (chuẩn v8: 0.10).",
            plainMeaning = "Hợp nhất lực phanh giảm tốc (khi tay bạn chủ động chậm lại) và dải nhớt Gaussian tại độ cao đầu địch.",
            inGameFeel = "Cao hơn tạo cảm giác 'dính' êm khi tâm chạm vùng đầu; thấp hơn cho tâm trượt tự do nhẹ hơn.",
            increaseWhen = "Tăng lên 0.18–0.32 nếu khi bật Head-Lock Brake Pro tâm vẫn hơi trượt quá đầu.",
            decreaseWhen = "Hạ về 0.06–0.12 nếu thấy tâm hơi bị hãm nặng khi kéo liên hoàn.",
            formulaMath = "Damp = 1 − head_lock_strength × (0.45·Gaussian + 0.35·Decel)"
        ),
        "head_band_width" to RichParamExplanation(
            oneLiner = "Bề rộng vùng giữ đầu quy chiếu theo quãng kéo (chuẩn v8: 960px).",
            plainMeaning = "Xác định phạm vi chiều cao của dải vùng đầu dùng cho cả Head-Lock Brake Pro và Sliding Mode PD.",
            inGameFeel = "Rộng (900–1100px) giữ vùng thao tác thoáng tay không bị bó sớm; hẹp (450–700px) khóa đầu sát hơn.",
            increaseWhen = "Tăng nếu muốn tâm có thêm biên độ kéo lên trước khi chạm vùng hãm.",
            decreaseWhen = "Giảm nếu muốn vùng khóa đầu kích hoạt sớm hơn.",
            formulaMath = "TargetHead = 0.34..0.48 × head_band_width"
        ),
        "shot_delay_ms" to RichParamExplanation(
            oneLiner = "Cửa sổ thời gian ra đạn viên 1 (SMG: 48ms · AR: 65ms · Tap: 75ms).",
            plainMeaning = "Canh đúng khoảng thời gian từ lúc chạm nút bắn tới lúc viên đạn đầu tiên rời nòng để xả xung phá ngực trúng chuẩn tick bắn.",
            inGameFeel = "Khớp đúng nhịp từng dòng súng giúp viên 1 chạm đầu đúng thời điểm nổ súng.",
            increaseWhen = "Tăng lên 65–80ms khi bắn AR tốc độ chậm hoặc súng Tap.",
            decreaseWhen = "Hạ về 40–50ms khi bắn tiểu liên tốc độ cao (MP40/UMP/MAC10).",
            formulaMath = "Cửa sổ F1 hoạt động khi t ≤ shot_delay_ms"
        ),
        "jdrag_valley_boost" to RichParamExplanation(
            oneLiner = "Hệ số bứt lực khi móc ngược từ đáy chữ J lên đầu (chuẩn v8: 1.65x).",
            plainMeaning = "Tăng thêm lực kéo lên ngay sau khi ngón cái nhúng xuống tạo đáy chữ J, hòa hợp êm với Tầm Gần (không nhân đôi gây bay tâm).",
            inGameFeel = "Giúp cú móc chữ J bằng M1887/Lục Bạc bật gọn thẳng lên đầu cực dính.",
            increaseWhen = "Tăng lên 1.85–2.30x khi chơi Shotgun M1887/M1014 chuyên móc chữ J.",
            decreaseWhen = "Hạ về 1.30–1.55x nếu móc chữ J bị vượt quá đỉnh đầu.",
            formulaMath = "Envelope = max(J, CR) × (1 + 0.25·(min(J, CR) − 1))"
        ),
        "drive_cap_max" to RichParamExplanation(
            oneLiner = "Trần lực tối đa khi bật module Drive Cap (chuẩn v8: 52.0x).",
            plainMeaning = "Chặn trần tổng lực đầu ra nếu bạn bật module Drive Cap & Corridor để đảm bảo không bao giờ vượt quá một ngưỡng cứng.",
            inGameFeel = "Để cao (>=52x) không ảnh hưởng sức bốc; hạ thấp để kìm đỉnh kéo nếu thích siêu đầm.",
            increaseWhen = "Tăng lên 65–110x nếu bạn thấy lực phá ngực F1 bị bóp cụt khi bật Drive Cap.",
            decreaseWhen = "Giảm xuống 22–38x nếu bạn muốn chặn trần không cho tâm bay quá nhanh.",
            formulaMath = "Nếu bật Cap: Gain_Y = min(Gain_Y, max(drive_cap_max, gain_y_max))"
        ),
        "corridor_x_damp" to RichParamExplanation(
            oneLiner = "Độ giữ thẳng trục X khi kéo thẳng 0°–10° (chuẩn v8: 0.85x).",
            plainMeaning = "Làm dịu rung ngang nhỏ trong hành lang hẹp khi kéo thẳng đứng; tự động thả lỏng hoàn toàn ngay khi bạn kéo chéo theo địch chạy.",
            inGameFeel = "Giúp đường kéo thẳng đứng đi thẳng tắp vào giữa trán không bị rung lắc trái phải.",
            increaseWhen = "Tăng lên 0.90–0.98 nếu muốn trục ngang hoàn toàn tự do.",
            decreaseWhen = "Giảm xuống 0.55–0.75 nếu kéo thẳng hay bị lệch tay sang hai bên.",
            formulaMath = "Hành lang thẳng <10°: Gain_X = corridor_x_damp"
        ),
        "euro_min_cutoff" to RichParamExplanation(
            oneLiner = "Tần số cắt lọc rung tĩnh: CAO hơn = ít trễ hơn · THẤP hơn = êm hơn (v8: 11.0Hz).",
            plainMeaning = "Tần số nền f_min của bộ lọc 1€ (và độ nhạy nền của dự báo α-β-γ). Tăng cao giúp tín hiệu đi qua tức thì 0ms trễ; hạ thấp giúp lọc sạch rung tay.",
            inGameFeel = "11–18Hz cho cảm giác chạm dính tay gần như tức thì; 4–8Hz làm đường vuốt rất êm mượt.",
            increaseWhen = "Tăng lên 14–26Hz nếu muốn cảm ứng phản hồi siêu nhanh không độ trễ.",
            decreaseWhen = "Hạ xuống 5–9Hz nếu thấy tâm hơi rung nhẹ khi giữ tay chậm.",
            formulaMath = "f_c = euro_min_cutoff + euro_beta × 20·|v|/1000"
        ),
        "euro_beta" to RichParamExplanation(
            oneLiner = "Độ nhạy theo tốc độ của bộ lọc 1€ / tầm dự báo α-β-γ (v8: 0.45).",
            plainMeaning = "Khi tay vuốt nhanh, hệ số này mở toang bộ lọc để triệt tiêu độ trễ pha (và tăng tầm dự báo lookahead 6–12ms khi chọn B · α-β-γ).",
            inGameFeel = "Càng cao thì các cú hất đầu nhanh và đặt keo ngược càng nhạy bén, không bị đuôi trễ.",
            increaseWhen = "Tăng lên 0.70–1.50 để xóa sạch độ trễ khi hất nhanh cận chiến.",
            decreaseWhen = "Hạ về 0.20–0.35 nếu muốn đường kéo nhanh dịu và mượt hơn.",
            formulaMath = "α-β-γ Lookahead ∝ 0.08 + clamp(euro_beta / 2.2)"
        ),

        // === QUICK-SCOPE MACRO SPECS ===
        "qs_delay_ms" to RichParamExplanation(
            oneLiner = "Độ trễ trước khi tự bấm nút 2X sau khi lia nút bắn (chuẩn v8: 4ms).",
            plainMeaning = "Khoảng thời gian chờ tính bằng miligiây từ lúc phát hiện bạn lia nút bắn cho tới lúc Macro bơm cú chạm vào nút 2X.",
            inGameFeel = "0–6ms gần như bấm ngắm tức thì song song phát đạn đầu; 15–30ms cho phép bắn 1 nhịp trước rồi mới mở ngắm.",
            increaseWhen = "Tăng lên 10–25ms nếu game bị nuốt cú chạm 2X do bấm quá sát lúc chạm bắn.",
            decreaseWhen = "Hạ về 0–4ms để bật ngắm nhanh nhất ngay khi vừa lia nút bắn.",
            formulaMath = "t_tap2X = t_fire_drag + qs_delay_ms"
        ),
        "qs_hold_ms" to RichParamExplanation(
            oneLiner = "Thời gian giữ chạm ảo trên nút 2X để game nhận chắc chắn 100% (v8: 28ms).",
            plainMeaning = "Ở 60 FPS mỗi khung hình dài 16.7ms; giữ chạm 26–32ms đảm bảo Free Fire luôn bắt trọn sự kiện mở ống ngắm không bao giờ trượt.",
            inGameFeel = "Ngắn gọn không cảm thấy trễ nhưng đủ chắc chắn để bấm phát nào mở 2X phát đó.",
            increaseWhen = "Tăng lên 32–40ms nếu thỉnh thoảng thấy lia bắn mà ống ngắm không bật.",
            decreaseWhen = "Giảm xuống 20–24ms trên màn hình 120Hz muốn nhả chạm nhanh hơn.",
            formulaMath = "ACTION_DOWN(2X) → delay(qs_hold_ms) → ACTION_UP(2X)"
        ),
        "qs_trigger_px" to RichParamExplanation(
            oneLiner = "Quãng nhích nút bắn tối thiểu để tự kích hoạt bấm 2X (v8: 3px).",
            plainMeaning = "Chỉ khi ngón cái kéo nút bắn đi xa hơn số pixel này thì Macro mới tự bấm 2X — đặt 0px sẽ bấm ngay khoảnh khắc vừa chạm.",
            inGameFeel = "2–4px giúp nhấp nhẹ kiểm tra không tự bật ngắm nhầm, còn cứ lia kéo đầu là mở 2X ngay.",
            increaseWhen = "Tăng lên 6–10px nếu hay bị tự mở ngắm khi chỉ lỡ chạm nhẹ nút bắn.",
            decreaseWhen = "Hạ về 0–2px để vừa chạm nút bắn là bật ngắm tức thì.",
            formulaMath = "Trigger khi Δy_fire ≥ qs_trigger_px"
        ),
        "qs_cooldown_ms" to RichParamExplanation(
            oneLiner = "Khoảng nghỉ chống bấm đúp làm tắt nhầm ống ngắm (v8: 220ms).",
            plainMeaning = "Sau khi vừa tự bấm mở 2X, Macro khóa tạm trong thời gian này để tránh việc bạn nhấp nút bắn liên tiếp làm tự bấm tắt ống ngắm.",
            inGameFeel = "Giữ trạng thái mở ngắm ổn định, không bị chớp tắt liên tục khi tap nhanh.",
            increaseWhen = "Tăng lên 280–360ms nếu bạn hay nhấp bắn liên tục bị tắt nhầm 2X.",
            decreaseWhen = "Hạ xuống 140–180ms nếu bạn thích nhịp bật-tắt Quick-Scope siêu nhanh.",
            formulaMath = "Chặn kích hoạt lại khi (now − last_qs) < qs_cooldown_ms"
        ),

        // === STEADY CLIMB 100HZ MACRO SPECS ===
        "sc_speed_pxs" to RichParamExplanation(
            oneLiner = "Tốc độ kéo bù 100Hz từ viên 2 trở đi (chuẩn v8: 1350 px/s, trần 7200).",
            plainMeaning = "Macro chạy song song trên Slot-8 bơm lực trượt lên đều đặn 100 lần/giây ngay khi bạn sấy sang viên 2+, tự cuốn lại (ratchet) không hết biên.",
            inGameFeel = "Càng cao thì sấy nguyên băng MP40/UMP càng tự trượt lên đầu nhẹ như không, ngắt <1ms ngay khi nhả tay hoặc đặt keo.",
            increaseWhen = "Tăng lên 1600–2800 px/s nếu sấy băng dài vẫn thấy đạn tụt xuống thân.",
            decreaseWhen = "Hạ xuống 850–1150 px/s nếu sấy dài bị Macro đẩy tâm bay cao quá đầu.",
            formulaMath = "Slot-8 Step = sc_speed_pxs / 100Hz (220ms đầu ×1.28)"
        ),
        "sc_duration_ms" to RichParamExplanation(
            oneLiner = "Thời gian tối đa Macro kéo bù duy trì trong một lần sấy (v8: 1200ms).",
            plainMeaning = "Tổng thời lượng trợ lực tối đa cho một cú giữ nút bắn liên tục; tự động ngắt ngay lập tức nếu bạn nhả tay hoặc vuốt xuống đặt keo trước thời hạn.",
            inGameFeel = "1200ms phủ trọn một đợt sấy 12–18 viên tiểu liên/AR.",
            increaseWhen = "Tăng lên 1600–2200ms nếu bạn hay giữ sấy nguyên băng 30 viên không nhả.",
            decreaseWhen = "Giảm xuống 600–900ms nếu bạn chỉ bắn loạt ngắn 4–6 viên.",
            formulaMath = "Dừng khi elapsed ≥ sc_duration_ms HOẶC thả tay / kéo keo"
        ),
        "sc_delay_ms" to RichParamExplanation(
            oneLiner = "Độ trễ trước khi bật Macro kéo bù sau khi lia bắn (chuẩn v8: 28ms).",
            plainMeaning = "Nhường 28ms đầu tiên cho cú kéo viên 1 thật của tay bạn, sau đó đúng nhịp viên 2 mới kích hoạt trợ lực kéo đều.",
            inGameFeel = "20–35ms nối mượt từ viên 1 sang viên 2 mà không làm giật cú bắn đầu.",
            increaseWhen = "Tăng lên 45–80ms nếu muốn bắn One-Tap 1 viên không dính Macro.",
            decreaseWhen = "Hạ về 16–22ms nếu muốn trợ lực vào ngay lập tức cho MP40/UMP.",
            formulaMath = "Bắt đầu bơm Slot-8 tại t = sc_delay_ms"
        ),
        "sc_decel_pxs" to RichParamExplanation(
            oneLiner = "Ngưỡng tốc tay vào trợ lực: 0 = luôn tự bơm từ viên 2 (chuẩn v8: 0 px/s).",
            plainMeaning = "Nếu đặt 0, Macro luôn tự trợ lực sau sc_delay_ms mỗi khi lia bắn. Nếu đặt >0 (vd 300 px/s), Macro chỉ bật khi tốc tay bạn chậm xuống dưới mức đó.",
            inGameFeel = "Đặt 0 cho cảm giác nhẹ đều nhất quán 100% mọi lần sấy; đặt 250–450 nếu chỉ muốn trợ lực lúc tay bị đuối.",
            increaseWhen = "Tăng lên 240–420 px/s nếu bạn chỉ muốn Macro đỡ tay khi ngón cái dừng/chậm lại.",
            decreaseWhen = "Đặt về 0 px/s để đảm bảo viên 2+ lúc nào cũng được trợ lực đều tay.",
            formulaMath = "Active khi (sc_decel_pxs == 0) HOẶC (v_thumb ≤ sc_decel_pxs)"
        )
    )

    fun hasExplicitKey(key: String): Boolean = paramMap.containsKey(key)

    fun forKey(key: String): RichParamExplanation {
        paramMap[key]?.let { return it }
        val spec = SliderCatalog.byKey(key)
        return RichParamExplanation(
            oneLiner = spec?.description ?: "Thông số tinh chỉnh cảm ứng chuyên sâu.",
            plainMeaning = spec?.description ?: "Điều chỉnh hệ số đầu ra của bộ máy kéo tâm theo thời gian thực.",
            inGameFeel = "Tăng để tăng cường tác động của thông số này, giảm để cảm giác dịu và đầm hơn.",
            increaseWhen = "Tăng khi cần lực hoặc độ nhạy ở tầng này mạnh hơn.",
            decreaseWhen = "Giảm khi cảm thấy quá gắt hoặc vượt quá tầm kiểm soát.",
            formulaMath = "Khóa hệ thống: $key"
        )
    }

    fun forMaster(masterId: String): RichParamExplanation =
        masterExplanations[masterId] ?: masterExplanations.getValue("master_lift_sustain")
}
