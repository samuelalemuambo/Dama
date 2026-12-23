package com.example.data

import com.example.domain.BoardState
import com.example.domain.PlayerColor
import com.example.domain.RuleVariant

object RepertoireRepository {

    val openings: List<OpeningLine> = listOf(
        // ==================== 1. 9–13 WING (3 variations) ====================
        OpeningLine(
            id = "et_abay_fork",
            name = "Abay Fork",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_9_13,
            variationLabel = "Main Line",
            category = "Tactical Force",
            difficulty = DifficultyTier.MASTER,
            summary = "Invites rapid diagonal exchanges that punish anyone who miscounts backward or double jumps.",
            keyIdea = "Always trace both forward and backward jumps before settling any piece in the center.",
            dangerWarning = "Missing a hidden backward jump forfeits your entire plan under Tankegna rules.",
            steps = listOf(
                OpeningMoveStep("9-13", "Tempts White onto the classic Abay river diagonal."),
                OpeningMoveStep("23-18", "White steps boldly into the central seam."),
                OpeningMoveStep("11-15", "Black strikes immediately to create double-direction forks."),
                OpeningMoveStep("18x11", "Forced capture clearing the right seam."),
                OpeningMoveStep("8x15", "Recapture restores balance with surging momentum down the middle.")
            ),
            mistake = OpeningMistake(
                title = "Neglecting 11-15 Counterplay",
                branchAfterPly = 2,
                blunderNotation = "13-17",
                blunderExplanation = "Pushing 13-17 allows an immediate central skewer while your left double corner stays loose.",
                punishLine = listOf(
                    OpeningMoveStep("22x13", "White captures cleanly and attacks deep into Black's flank."),
                    OpeningMoveStep("10-14", "Black scrambles to block the runaway line."),
                    OpeningMoveStep("18x9", "White slashes through the center with overwhelming tempo.")
                ),
                takeaway = "Strike back immediately with 11-15 against White's central wedge."
            )
        ),
        OpeningLine(
            id = "et_913_gibe_rim",
            name = "Gibe Rim Exchange",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_9_13,
            variationLabel = "Flank Clamp",
            category = "Fortress",
            difficulty = DifficultyTier.FOUNDATION,
            summary = "Locks both wings early after 9-13, preparing a solid central strike on square 14.",
            keyIdea = "Meet White's 22-18 challenge calmly by building edge support before opening the center.",
            dangerWarning = "Avoid leaving square 14 undefended after White plays 24-20.",
            steps = listOf(
                OpeningMoveStep("9-13", "Quiet left-side start guarding against diagonal skewers."),
                OpeningMoveStep("22-18", "White immediately contests the middle seam."),
                OpeningMoveStep("12-16", "Black clamps the opposite edge to avoid being squeezed."),
                OpeningMoveStep("24-20", "White mirrors the flank grip."),
                OpeningMoveStep("10-14", "Prepares central counter-pressure from a compact structure.")
            )
        ),
        OpeningLine(
            id = "et_913_dega_counter",
            name = "Dega Left Counter",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_9_13,
            variationLabel = "Center Trade",
            category = "Counter-Attack",
            difficulty = DifficultyTier.INTERMEDIATE,
            summary = "Turns the passive-looking 9-13 start into a crisp central trade against 24-20.",
            keyIdea = "Punish White's slow 24-20 edge move by contesting 15 right away.",
            dangerWarning = "Pushing 13-17 early hands White a free central breakthrough.",
            steps = listOf(
                OpeningMoveStep("9-13", "Draws White away from the central diagonal."),
                OpeningMoveStep("24-20", "White plays cautiously along the rim."),
                OpeningMoveStep("11-15", "Black grabs the center square immediately."),
                OpeningMoveStep("22-18", "White challenges late."),
                OpeningMoveStep("15x22", "Black opens the seam cleanly."),
                OpeningMoveStep("25x18", "Position stays dynamic with Black keeping solid back-rank guards.")
            ),
            mistake = OpeningMistake(
                title = "Overpushing 13-17",
                branchAfterPly = 2,
                blunderNotation = "13-17",
                blunderExplanation = "Drifting to 17 without center backup leaves a glaring hole on 14 and drops a piece immediately.",
                punishLine = listOf(
                    OpeningMoveStep("22x13", "White snaps cleanly over 17 into Black's wing."),
                    OpeningMoveStep("10-14", "Black tries to hold the left diagonal."),
                    OpeningMoveStep("26-22", "White consolidates with an extra piece and complete control.")
                ),
                takeaway = "Always fight back for square 15 with 11-15 after 9-13, 24-20."
            )
        ),

        // ==================== 2. 9–14 DOUBLE CORNER (3 variations) ====================
        OpeningLine(
            id = "et_shewa_counter",
            name = "Shewa Counter",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_9_14,
            variationLabel = "Main Line",
            category = "Counter-Attack",
            difficulty = DifficultyTier.INTERMEDIATE,
            summary = "A calm counter-attacking repertoire built for sharp Ethiopian coffee-house Dama matches.",
            keyIdea = "Invite White to expand too far, then spring a backward-capture trap.",
            dangerWarning = "Stay alert to sudden long-diagonal sacrifices.",
            steps = listOf(
                OpeningMoveStep("9-14", "Controlled start guarding the left double corner."),
                OpeningMoveStep("22-18", "White claims space."),
                OpeningMoveStep("11-15", "Active counter-strike into the middle."),
                OpeningMoveStep("18x9", "Forced jump."),
                OpeningMoveStep("5x14", "Clean recapture keeping both flanks ready for tactical strikes.")
            )
        ),
        OpeningLine(
            id = "et_omo_pivot",
            name = "Omo Valley Pivot",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_9_14,
            variationLabel = "Pivot Trap",
            category = "Counter-Attack",
            difficulty = DifficultyTier.INTERMEDIATE,
            summary = "Develops calmly from the left double corner while setting layered tactical webs.",
            keyIdea = "Bring up 11-15 support before marching 14-18 into contact.",
            dangerWarning = "Rushing 14-18 without backing hands White an easy central wedge.",
            steps = listOf(
                OpeningMoveStep("9-14", "Develops from the left double corner while anchoring the back row."),
                OpeningMoveStep("24-19", "White expands calmly on the opposite wing."),
                OpeningMoveStep("11-15", "Claims central flexibility."),
                OpeningMoveStep("28-24", "Refills the edge carefully without loosening the center."),
                OpeningMoveStep("14-18", "Tests White's nerve with a protected central wedge.")
            ),
            mistake = OpeningMistake(
                title = "Unsupported 14-18 Rush",
                branchAfterPly = 2,
                blunderNotation = "14-18",
                blunderExplanation = "Dashing straight into 18 without 11-15 backing lets White strike instantly.",
                punishLine = listOf(
                    OpeningMoveStep("22x15", "Forced jump rips open Black's front line."),
                    OpeningMoveStep("11x18", "Black recaptures awkwardly with an exposed diagonal."),
                    OpeningMoveStep("23x14", "White claims a crushing wedge deep on square 14.")
                ),
                takeaway = "Bring up 11-15 support before marching 14-18."
            )
        ),
        OpeningLine(
            id = "et_914_aksum_shield",
            name = "Aksum Corner Shield",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_9_14,
            variationLabel = "Anti-23-19",
            category = "Fortress",
            difficulty = DifficultyTier.FOUNDATION,
            summary = "Neutralizes White's sharp 23-19 reply by keeping the classic 8-11 triangle intact.",
            keyIdea = "Reinforce 15 with 8-11 after trading out any threat to your left corner.",
            dangerWarning = "Never step 14-18 blindly while square 22 still attacks 15.",
            steps = listOf(
                OpeningMoveStep("9-14", "Protects the signature left double corner immediately."),
                OpeningMoveStep("23-19", "White fights straight for the central diagonal."),
                OpeningMoveStep("11-15", "Black strikes the heart of the board."),
                OpeningMoveStep("22-17", "White presses the flank to restrict 14."),
                OpeningMoveStep("8-11", "Solid support holding every diagonal together.")
            )
        ),

        // ==================== 3. 10–14 SPEAR (3 variations) ====================
        OpeningLine(
            id = "et_addis_spearhead",
            name = "Addis Spearhead",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_10_14,
            variationLabel = "Main Line",
            category = "Aggressive Dama",
            difficulty = DifficultyTier.INTERMEDIATE,
            summary = "A sharp opening that clears the central seam to race toward a dominant flying Dama.",
            keyIdea = "Trade symmetrically on 15 to clear lanes for your own king breakthrough.",
            dangerWarning = "Keep your king row defended—an unguarded back rank lets a flying Dama sweep the board.",
            steps = listOf(
                OpeningMoveStep("10-14", "Sharp diagonal push toward the middle."),
                OpeningMoveStep("23-19", "White fights for the high diagonal."),
                OpeningMoveStep("14-18", "Bold wedge pressuring both 22 and 23."),
                OpeningMoveStep("22x15", "Forced forward jump."),
                OpeningMoveStep("11x18", "Black retakes on 18, seizing an active central outpost.")
            ),
            mistake = OpeningMistake(
                title = "Drifting Wrong-Side (14-17)",
                branchAfterPly = 2,
                blunderNotation = "14-17",
                blunderExplanation = "Sliding outward to 17 instead of wedging 14-18 surrenders the entire central diagonal.",
                punishLine = listOf(
                    OpeningMoveStep("21x14", "White captures straight toward Black's left double corner."),
                    OpeningMoveStep("9x18", "Black recaptures awkwardly, stranding the flank."),
                    OpeningMoveStep("22x15", "White wins tempo and opens an attacking highway toward the crownhead.")
                ),
                takeaway = "Wedge directly toward the center (14-18), never drift weakly to 17."
            )
        ),
        OpeningLine(
            id = "et_bale_counter",
            name = "Bale Counter",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_10_14,
            variationLabel = "Solid Wall",
            category = "Counter-Attack",
            difficulty = DifficultyTier.MASTER,
            summary = "A patient 10-14 system inviting White forward before unleashing tactical counter-jumps.",
            keyIdea = "Keep strong triangles ready on 6-9-10 to defend against flying Dama threats.",
            dangerWarning = "Never trade into 22-18 without backing square 7.",
            steps = listOf(
                OpeningMoveStep("10-14", "Calm, venomous opening contesting the center quietly."),
                OpeningMoveStep("22-18", "White challenges immediately."),
                OpeningMoveStep("12-16", "Black develops flexibly along the flank."),
                OpeningMoveStep("24-20", "White clamps 16 to avoid lateral infiltration."),
                OpeningMoveStep("7-10", "Patient consolidation strengthening the entire center wall.")
            )
        ),
        OpeningLine(
            id = "et_1014_rift_wedge",
            name = "Rift Valley Wedge",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_10_14,
            variationLabel = "Back-Snap Trap",
            category = "Tactical Force",
            difficulty = DifficultyTier.FOUNDATION,
            summary = "Refills square 10 before marching 11-15 to stop White's brutal backward-then-forward double capture.",
            keyIdea = "Fill square 10 with 7-10 before contesting 15 whenever a White piece stands on 19.",
            dangerWarning = "Playing 11-15 with square 10 empty allows an instant 19x10x17 double jump!",
            steps = listOf(
                OpeningMoveStep("10-14", "Flexible central move threatening 14-18."),
                OpeningMoveStep("24-19", "White develops on the high side, aiming backward at square 10."),
                OpeningMoveStep("7-10", "Smart Ethiopian defense! Plugs square 10 to neutralize 19x10x17."),
                OpeningMoveStep("22-18", "White pivots to contest the middle."),
                OpeningMoveStep("11-15", "Now 11-15 is completely safe and fights for the center.")
            ),
            mistake = OpeningMistake(
                title = "Falling for 19x10x17",
                branchAfterPly = 2,
                blunderNotation = "11-15",
                blunderExplanation = "Moving 11-15 while square 10 is empty lets White jump backward over 15 to 10, then forward over 14 to 17!",
                punishLine = listOf(
                    OpeningMoveStep("19x10x17", "Brutal Dama double jump! White sweeps both 15 and 14 in a single turn."),
                    OpeningMoveStep("7-10", "Black tries to recover down two pieces in a shattered position."),
                    OpeningMoveStep("17-13", "White marches deeper into Black's camp two full pieces ahead!")
                ),
                takeaway = "Always check if square 10 is open before playing 11-15 against 24-19!"
            )
        ),

        // ==================== 4. 10–15 KELSO (3 variations) ====================
        OpeningLine(
            id = "et_axum_break",
            name = "Axum Breakthrough",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_10_15,
            variationLabel = "Main Line",
            category = "Aggressive Dama",
            difficulty = DifficultyTier.MASTER,
            summary = "A bold tempo-heavy system aiming to punch through early and promote a flying Dama.",
            keyIdea = "Trade slightly off-balance only when your flying king arrives first with open diagonals.",
            dangerWarning = "Verify every forward and backward capture option before initiating the breakthrough.",
            steps = listOf(
                OpeningMoveStep("10-15", "Claims rapid central tempo."),
                OpeningMoveStep("22-18", "White meets the challenge head-on."),
                OpeningMoveStep("15x22", "Forces the diagonal open immediately."),
                OpeningMoveStep("25x18", "White reclaims 18."),
                OpeningMoveStep("11-15", "Immediate second wave keeps White under relentless pressure.")
            )
        ),
        OpeningLine(
            id = "et_1015_dessie_clash",
            name = "Dessie Diagonal Clash",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_10_15,
            variationLabel = "Trap Avoid",
            category = "Tactical Force",
            difficulty = DifficultyTier.INTERMEDIATE,
            summary = "Navigates the fiery 10-15 23-18 clash by reinforcing the wing instead of diving into 15-19.",
            keyIdea = "Support square 16 and keep the center tense before exchanging.",
            dangerWarning = "Lunging 15-19 into 24 drops material to a brutal jump sequence.",
            steps = listOf(
                OpeningMoveStep("10-15", "Sharp tempo start aiming directly at square 19."),
                OpeningMoveStep("23-18", "White strikes right beside your spearhead."),
                OpeningMoveStep("12-16", "Black builds calm flank support."),
                OpeningMoveStep("21-17", "White presses the left wing."),
                OpeningMoveStep("8-12", "Refills the back seam keeping every jump covered.")
            ),
            mistake = OpeningMistake(
                title = "Greedy 15-19 Lunge",
                branchAfterPly = 2,
                blunderNotation = "15-19",
                blunderExplanation = "Driving 15-19 without flank cover lets White capture cleanly straight back toward your back rank.",
                punishLine = listOf(
                    OpeningMoveStep("24x15", "White captures your spearhead cleanly, going a full piece ahead with a strong center."),
                    OpeningMoveStep("12-16", "Black scrambles to reorganize down a piece."),
                    OpeningMoveStep("21-17", "White presses both wings with overwhelming advantage.")
                ),
                takeaway = "Hold tension with 12-16 before diving into square 19."
            )
        ),
        OpeningLine(
            id = "et_1015_goha_anchor",
            name = "Goha Back-Anchor",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_10_15,
            variationLabel = "Swap Line",
            category = "Center Control",
            difficulty = DifficultyTier.FOUNDATION,
            summary = "Meets White's 24-19 immediately with a direct swap, leaving easy development on 11-15.",
            keyIdea = "Simplify the opening skirmish when White tries to build a slow flank wall.",
            dangerWarning = "Bring 11-15 out promptly so you never cede the entire center.",
            steps = listOf(
                OpeningMoveStep("10-15", "Claims rapid central presence."),
                OpeningMoveStep("24-19", "White tries to steer the game onto the rim."),
                OpeningMoveStep("15x24", "Direct capture opens the diagonal immediately."),
                OpeningMoveStep("28x19", "White recaptures toward the edge."),
                OpeningMoveStep("7-10", "Refills square 10 so White cannot snap backward over a future 11-15."),
                OpeningMoveStep("22-18", "Balanced central battle begins with Black's left corner safe.")
            )
        ),

        // ==================== 5. 11–15 CLASSIC (7 variations) ====================
        OpeningLine(
            id = "et_tankegna_center",
            name = "Tankegna Center",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_11_15,
            variationLabel = "Main Line",
            category = "Center Control",
            difficulty = DifficultyTier.FOUNDATION,
            summary = "A prized Ethiopian Dama setup built around controlling the center while setting backward-capture traps.",
            keyIdea = "In Tankegna Dama, captures are mandatory with no majority rule—compare every jump line to pick the strongest reply.",
            dangerWarning = "Never line up two pieces diagonally with an open gap behind them unless it's a trap.",
            steps = listOf(
                OpeningMoveStep("11-15", "Establishes strong central presence on the main Dama diagonal."),
                OpeningMoveStep("22-18", "Direct confrontation testing central capture geometry."),
                OpeningMoveStep("15x22", "Mandatory capture opening the diagonal."),
                OpeningMoveStep("25x18", "White maintains a strong central wall."),
                OpeningMoveStep("10-14", "Prepares a flexible counter against 18 without exposing 2-for-1 lines.")
            ),
            mistake = OpeningMistake(
                title = "Pushing 9-14 Too Early",
                branchAfterPly = 4,
                blunderNotation = "9-14",
                blunderExplanation = "Moving 9-14 instead of 10-14 opens a lethal forward-and-back lane into the left double corner.",
                punishLine = listOf(
                    OpeningMoveStep("18x9", "White snaps cleanly onto square 9, splitting Black's back wall."),
                    OpeningMoveStep("5x14", "Black recaptures, leaving a jagged hole behind square 14."),
                    OpeningMoveStep("29-25", "White regroups calmly with superior back-rank structure and central control.")
                ),
                takeaway = "Prefer 10-14 to contest 18 without gifting square 9."
            )
        ),
        OpeningLine(
            id = "et_harar_wall",
            name = "Harar Classic",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_11_15,
            variationLabel = "Old Faithful",
            category = "Classical Center",
            difficulty = DifficultyTier.FOUNDATION,
            summary = "A timeless central clash fighting directly for squares 14, 15, and 18 on the Ethiopian board.",
            keyIdea = "Hold the 11-15 beachhead and keep your back row intact until the middlegame.",
            dangerWarning = "Advancing 9-13 too early hands White sharp counter-pressure against 14.",
            steps = listOf(
                OpeningMoveStep("11-15", "Black claims the heart of the board."),
                OpeningMoveStep("23-19", "White contests 15 directly with the strongest traditional reply."),
                OpeningMoveStep("8-11", "Black reinforces 15 with a classic supporting triangle."),
                OpeningMoveStep("22-17", "White challenges Black's center and frees the back line."),
                OpeningMoveStep("4-8", "Developing smoothly while keeping the back rank fortified.")
            ),
            mistake = OpeningMistake(
                title = "Premature 9-13 Push",
                branchAfterPly = 4,
                blunderNotation = "9-13",
                blunderExplanation = "Moving 9-13 weakens square 14 and commits the edge too soon before finishing back-rank development.",
                punishLine = listOf(
                    OpeningMoveStep("17-14", "White drives straight into the gap left on square 14."),
                    OpeningMoveStep("10x17", "Forced recapture exposes square 18 and Black's back row."),
                    OpeningMoveStep("21x14", "White plants a crushing outpost deep in Black's camp.")
                ),
                takeaway = "Keep your king-row reserve anchored with 4-8 instead of opening 9-13 early."
            )
        ),
        OpeningLine(
            id = "et_bahir_diagonal",
            name = "Bahir Dar Diagonal",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_11_15,
            variationLabel = "Back-Snap Trap",
            category = "Tactical Force",
            difficulty = DifficultyTier.INTERMEDIATE,
            summary = "Opens the central diagonal quickly to expose backward-capture blind spots.",
            keyIdea = "Hold square 15 with 8-11 so White cannot snap back over an isolated wedge.",
            dangerWarning = "Vacating 15 prematurely allows devastating double captures under Dama rules.",
            steps = listOf(
                OpeningMoveStep("11-15", "Opens the central diagonal while keeping rear guards tight."),
                OpeningMoveStep("23-19", "Classic contest across the main highway."),
                OpeningMoveStep("9-14", "Tightens the left diagonal and guards backward-jump lines."),
                OpeningMoveStep("22-17", "White pushes toward the edge to limit Black's center freedom."),
                OpeningMoveStep("8-11", "Reinforces 15 and avoids any double-direction multi-jumps.")
            ),
            mistake = OpeningMistake(
                title = "Vacating Square 15 (15-18)",
                branchAfterPly = 4,
                blunderNotation = "15-18",
                blunderExplanation = "Abandoning square 15 before developing 8-11 lets White trigger a lethal forward-and-back double capture.",
                punishLine = listOf(
                    OpeningMoveStep("19-16", "White baits the right wing to open square 15."),
                    OpeningMoveStep("12x19", "Mandatory jump removes White's decoy."),
                    OpeningMoveStep("24x15x22", "Devastating Dama double capture! White jumps 19 forward to 15, then snaps backward over 18 to 22.")
                ),
                takeaway = "Always defend square 15 with 8-11 before stepping aside to 18."
            )
        ),
        OpeningLine(
            id = "et_awash_cross",
            name = "Awash Cross",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_11_15,
            variationLabel = "Cross (23-18)",
            category = "Tactical Force",
            difficulty = DifficultyTier.FOUNDATION,
            summary = "Immediate center confrontation on 15 and 18 testing backward and double-capture awareness.",
            keyIdea = "Develop steadily with 4-8 after reinforcing 15; avoid greedy early lunges.",
            dangerWarning = "Forcing 15-19 into 24 drops a full piece to a double jump.",
            steps = listOf(
                OpeningMoveStep("11-15", "Black claims the center lane."),
                OpeningMoveStep("23-18", "The Cross! Immediate confrontation across the center seam."),
                OpeningMoveStep("8-11", "Solid defense; Black stays flexible for either flank."),
                OpeningMoveStep("27-23", "White fortifies 18 and prepares to support with 26-22."),
                OpeningMoveStep("4-8", "Black improves development while keeping the back rank anchored."),
                OpeningMoveStep("23-19", "White keeps dynamic pressure across both wings.")
            ),
            mistake = OpeningMistake(
                title = "Blundering a Piece with 15-19",
                branchAfterPly = 4,
                blunderNotation = "15-19",
                blunderExplanation = "Advancing 15-19 after 27-23 allows White a devastating double capture across 19 and 11.",
                punishLine = listOf(
                    OpeningMoveStep("24x15x8", "Double jump! White grabs both 19 and 11, landing deep on square 8."),
                    OpeningMoveStep("4x11", "Black recaptures once, but emerges a full piece down with a shattered center.")
                ),
                takeaway = "Develop quietly with 4-8 instead of forcing 15-19 into 24."
            )
        ),
        OpeningLine(
            id = "et_tigray_spear",
            name = "Highland Dyke",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_11_15,
            variationLabel = "Dyke (15-19)",
            category = "Aggressive Dama",
            difficulty = DifficultyTier.INTERMEDIATE,
            summary = "Drives a spearhead deep into square 19 to split the board and fight for flying-king highways.",
            keyIdea = "Keep rear triangles sealed so White cannot punish your extended wedge from behind.",
            dangerWarning = "Stepping to 18 instead of 19 surrenders the entire center outpost.",
            steps = listOf(
                OpeningMoveStep("11-15", "Black sets up the central pivot."),
                OpeningMoveStep("22-17", "White steps wide to contest the edge."),
                OpeningMoveStep("15-19", "The spearhead thrust! Black drives deep into White territory."),
                OpeningMoveStep("23x16", "Forced recapture draws Black's wing into action."),
                OpeningMoveStep("12x19", "Black locks down square 19 with active play."),
                OpeningMoveStep("24x15", "White clears the spearhead while Black keeps strong counterplay.")
            ),
            mistake = OpeningMistake(
                title = "Weak 15-18 Slip",
                branchAfterPly = 2,
                blunderNotation = "15-18",
                blunderExplanation = "Stepping to 18 instead of 19 invites a double exchange that shatters Black's center.",
                punishLine = listOf(
                    OpeningMoveStep("23x14", "White captures right into the heart of Black's formation."),
                    OpeningMoveStep("9x18", "Forced recapture leaves Black overextended on 18."),
                    OpeningMoveStep("17-14", "White counter-strikes immediately along the open seam.")
                ),
                takeaway = "Push 15-19 to force play on your terms; 15-18 surrenders the outpost."
            )
        ),
        OpeningLine(
            id = "et_mekelle_exchange",
            name = "Mekelle Exchange",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_11_15,
            variationLabel = "Single Corner",
            category = "Classical Center",
            difficulty = DifficultyTier.FOUNDATION,
            summary = "Simplifies quickly with a symmetric center trade favoring clean Dama endgame calculation.",
            keyIdea = "After trading on 18, contest the center promptly with 8-11 rather than drifting to the rim.",
            dangerWarning = "Allowing 18-15 unchallenged hems in your left double corner.",
            steps = listOf(
                OpeningMoveStep("11-15", "Black opens along the main diagonal."),
                OpeningMoveStep("22-18", "White immediately triggers the center exchange."),
                OpeningMoveStep("15x22", "Mandatory capture removes White's outpost."),
                OpeningMoveStep("25x18", "White recaptures toward the center."),
                OpeningMoveStep("8-11", "Black prepares to challenge 18 with 11-15 or 10-14."),
                OpeningMoveStep("29-25", "White rebuilds the back-rank bridge.")
            ),
            mistake = OpeningMistake(
                title = "Rim Drift (12-16)",
                branchAfterPly = 4,
                blunderNotation = "12-16",
                blunderExplanation = "Drifting to the rim with 12-16 leaves center square 18 completely uncontested.",
                punishLine = listOf(
                    OpeningMoveStep("24-19", "White expands immediately, commanding the main highway."),
                    OpeningMoveStep("8-12", "Black is forced into passive edge defense."),
                    OpeningMoveStep("18-15", "White wedges deep while Black's flank pieces watch helplessly.")
                ),
                takeaway = "Contest the center with 8-11 after trading on 18."
            )
        ),
        OpeningLine(
            id = "et_lalibela_cross",
            name = "Lalibela Cross",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_11_15,
            variationLabel = "Sharp Cross",
            category = "Tactical Force",
            difficulty = DifficultyTier.INTERMEDIATE,
            summary = "Creates an interlocking cross of diagonals built for multi-capture tactical fireworks.",
            keyIdea = "Double-check both forward and backward chains after every single exchange.",
            dangerWarning = "Avoid leaving isolated pieces on 18 or 15 during heavy exchanges.",
            steps = listOf(
                OpeningMoveStep("11-15", "Steps onto the golden central square."),
                OpeningMoveStep("23-18", "White answers directly in the center seam."),
                OpeningMoveStep("9-14", "Black completes the cross geometry on the left wing."),
                OpeningMoveStep("18x11", "Mandatory capture opening the center highway."),
                OpeningMoveStep("8x15", "Recapture builds strong pressure with both wings intact.")
            )
        ),

        // ==================== 6. 11–16 BRISTOL (3 variations) ====================
        OpeningLine(
            id = "et_gondar_shield",
            name = "Gondar Double-Corner",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_11_16,
            variationLabel = "Main Line",
            category = "Fortress",
            difficulty = DifficultyTier.FOUNDATION,
            summary = "Protects the signature left double corner first while slowly rotating forces toward the center.",
            keyIdea = "With the double corner on the left in Ethiopian Dama, keep your anchor fortress solid before attacking.",
            dangerWarning = "Never leave both squares behind your center open to a flying king raid.",
            steps = listOf(
                OpeningMoveStep("11-16", "Controls the side highway cleanly."),
                OpeningMoveStep("22-18", "White strikes for center space."),
                OpeningMoveStep("10-14", "Immediate layered counter-pressure."),
                OpeningMoveStep("25-22", "White supports 18 while keeping the back wall strong."),
                OpeningMoveStep("7-10", "Rebuilds the sturdy Gondar shield ready for tactical trades.")
            )
        ),
        OpeningLine(
            id = "et_simien_bind",
            name = "Simien Rim Bind",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_11_16,
            variationLabel = "Flank Wedge",
            category = "Fortress",
            difficulty = DifficultyTier.MASTER,
            summary = "Uses disciplined flank development (11-16) to lure White into overextending the center.",
            keyIdea = "Keep the back rank closed while counter-striking along the 16-19 wedge.",
            dangerWarning = "Watch for sudden 24-20 clamps pinning your flank.",
            steps = listOf(
                OpeningMoveStep("11-16", "Disciplined flank start bypassing early center clashes."),
                OpeningMoveStep("24-20", "White meets the flank head-on to clamp square 16."),
                OpeningMoveStep("16-19", "Black wedges deep, forcing an immediate exchange."),
                OpeningMoveStep("23x16", "Mandatory jump toward the edge."),
                OpeningMoveStep("12x19", "Black restores balance with active outpost play on 19.")
            )
        ),
        OpeningLine(
            id = "et_1116_tana_strike",
            name = "Tana Flank Strike",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_11_16,
            variationLabel = "Anti-23-18",
            category = "Aggressive Dama",
            difficulty = DifficultyTier.INTERMEDIATE,
            summary = "Answers White's bold 23-18 cross directly with 16-19 to slice open the flank.",
            keyIdea = "Seize square 19 immediately before White finishes clamping your side edge.",
            dangerWarning = "Ignoring 23-18 by playing 10-14 passively exposes a loose back wall.",
            steps = listOf(
                OpeningMoveStep("11-16", "Unusual side-highway opening avoiding standard theory."),
                OpeningMoveStep("23-18", "White claims central space immediately."),
                OpeningMoveStep("16-19", "Sharp counter-strike hitting square 24 directly."),
                OpeningMoveStep("24x15", "Forced forward capture opening the diagonal."),
                OpeningMoveStep("10x19", "Black anchors solidly on 19 with brisk counterplay.")
            ),
            mistake = OpeningMistake(
                title = "Passive 10-14 Reply",
                branchAfterPly = 2,
                blunderNotation = "10-14",
                blunderExplanation = "Allowing 18-14 or losing control of 19 without challenging 24 lets White dominate the center.",
                punishLine = listOf(
                    OpeningMoveStep("18-15", "White drives straight into the heart of the board, clamping Black's center."),
                    OpeningMoveStep("7-10", "Black tries to reinforce the back wall passively."),
                    OpeningMoveStep("24-19", "White commands every central square while Black stays badly cramped.")
                ),
                takeaway = "Meet 11-16, 23-18 actively with 16-19 instead of playing passively."
            )
        ),

        // ==================== 7. 12–16 DUNDEE (3 variations) ====================
        OpeningLine(
            id = "et_wanza_wall",
            name = "Wanza Wall",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_12_16,
            variationLabel = "Main Line",
            category = "Fortress",
            difficulty = DifficultyTier.FOUNDATION,
            summary = "Builds a compact flank wall named after prized Ethiopian wanza wood to block long-range flying kings.",
            keyIdea = "Solid clusters eliminate landing squares for enemy flying kings and backward jumps.",
            dangerWarning = "Too much passivity lets White dominate squares 14 and 15 unchallenged.",
            steps = listOf(
                OpeningMoveStep("12-16", "Edge-first discipline keeping the back rank airtight."),
                OpeningMoveStep("24-20", "White mirrors the flank structure."),
                OpeningMoveStep("8-12", "Rebuilds the sturdy Wanza Wall."),
                OpeningMoveStep("22-18", "White pivots to contest the center."),
                OpeningMoveStep("4-8", "Quiet consolidation awaiting a multi-jump opportunity.")
            )
        ),
        OpeningLine(
            id = "et_1216_hawassa_wedge",
            name = "Hawassa Rim Wedge",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_12_16,
            variationLabel = "Edge Lock",
            category = "Counter-Attack",
            difficulty = DifficultyTier.INTERMEDIATE,
            summary = "Pins White's right side with 16-20 before launching a surprise 11-15 center break.",
            keyIdea = "Restrict White's 24 piece first, then contest the center while White stays cramped.",
            dangerWarning = "Avoid hanging square 9 early with a rushed 9-14 move.",
            steps = listOf(
                OpeningMoveStep("12-16", "Outer rim opening setting subtle pressure."),
                OpeningMoveStep("22-18", "White races for the middle."),
                OpeningMoveStep("16-20", "Deep rim wedge clamping White's corner piece."),
                OpeningMoveStep("25-22", "White supports the center carefully."),
                OpeningMoveStep("11-15", "Black pivots powerfully into the heart of the board.")
            ),
            mistake = OpeningMistake(
                title = "Hanging the Corner (9-14)",
                branchAfterPly = 2,
                blunderNotation = "9-14",
                blunderExplanation = "Moving 9-14 while 12-16 sits on the rim immediately opens square 9 to capture.",
                punishLine = listOf(
                    OpeningMoveStep("18x9", "White slashes onto square 9, fracturing Black's back wall."),
                    OpeningMoveStep("5x14", "Black must recapture leaving a ragged left flank."),
                    OpeningMoveStep("24-20", "White clamps 16 and dominates every lane.")
                ),
                takeaway = "Clamp the rim with 16-20 or reinforce first—never hang 9-14 prematurely."
            )
        ),
        OpeningLine(
            id = "et_1216_jimma_swap",
            name = "Jimma Center Swap",
            variant = RuleVariant.ETHIOPIAN,
            startGroup = OpeningStartGroup.START_12_16,
            variationLabel = "Sharp Swap",
            category = "Tactical Force",
            difficulty = DifficultyTier.MASTER,
            summary = "Punishes White's ambitious 23-19 reply with an immediate diagonal trade straight into the center.",
            keyIdea = "Clear White's 19 spearhead fast and follow immediately with 11-15.",
            dangerWarning = "Always follow the trade actively—slow moves let White crown first.",
            steps = listOf(
                OpeningMoveStep("12-16", "Stealth rim opening inviting overextension."),
                OpeningMoveStep("23-19", "White expands aggressively along the central lane."),
                OpeningMoveStep("16x23", "Direct tactical jump eliminating the outpost."),
                OpeningMoveStep("27x18", "Forced recapture leaves White's structure loose."),
                OpeningMoveStep("11-15", "Black seizes the center with energetic initiative.")
            )
        )
    )

    val traps: List<TrapPuzzle> = listOf(
        TrapPuzzle(
            id = "trap_et_majority_bait",
            title = "Tankegna Double Jump",
            variant = RuleVariant.ETHIOPIAN,
            difficulty = DifficultyTier.FOUNDATION,
            motif = "Multi-Jump",
            playerColor = PlayerColor.DARK,
            initialBoard = BoardState.fromSetup(
                darkMen = listOf(9, 12, 6),
                lightMen = listOf(14, 16, 22, 30),
                turn = PlayerColor.DARK,
                variant = RuleVariant.ETHIOPIAN
            ),
            prompt = "Black to move! Two jumps are legal—find the strongest capture line.",
            hint = "Skip the single jump 12x19 and take the stronger double jump 9x18x25.",
            solution = listOf(
                TrapStep(
                    expectedPlayerMove = "9x18x25",
                    forcedOpponentReply = null,
                    commentary = "Exact! Both 12x19 and 9x18x25 are legal with no majority rule, and 9x18x25 wins an extra piece."
                )
            ),
            conclusion = "With no majority capture rule, you choose which capture to take—always compare every jump branch to grab the strongest win."
        ),
        TrapPuzzle(
            id = "trap_et_single_shot",
            title = "Left Corner Pitch (2-for-1)",
            variant = RuleVariant.ETHIOPIAN,
            difficulty = DifficultyTier.FOUNDATION,
            motif = "2-for-1 Shot",
            playerColor = PlayerColor.DARK,
            initialBoard = BoardState.fromSetup(
                darkMen = listOf(8, 11, 14, 15, 6),
                lightMen = listOf(22, 23, 28, 30, 32),
                turn = PlayerColor.DARK,
                variant = RuleVariant.ETHIOPIAN
            ),
            prompt = "Black to move: sacrifice one piece to force a winning double jump!",
            hint = "Look at 15-18. White's capture on 22 is forced while square 14 shields the other jump.",
            solution = listOf(
                TrapStep(
                    expectedPlayerMove = "15-18",
                    forcedOpponentReply = "22x15",
                    commentary = "Brilliant pitch! White must jump 22x15, stepping straight into Black's 11 alignment."
                ),
                TrapStep(
                    expectedPlayerMove = "11x18x27",
                    forcedOpponentReply = null,
                    commentary = "Double jump! Black scoops up both 15 and 23 and marches toward the king row."
                )
            ),
            conclusion = "The pitch-and-sweep 2-for-1 is lethal in Ethiopian Dama. Block alternate jumps with your own pieces to make the bait strictly forced."
        ),
        TrapPuzzle(
            id = "trap_et_dama_sweep",
            title = "Addis Flying Dama Strike",
            variant = RuleVariant.ETHIOPIAN,
            difficulty = DifficultyTier.INTERMEDIATE,
            motif = "Flying Dama",
            playerColor = PlayerColor.DARK,
            initialBoard = BoardState.fromSetup(
                darkKings = listOf(4),
                darkMen = listOf(9, 10),
                lightMen = listOf(11, 23, 30, 32),
                turn = PlayerColor.DARK,
                variant = RuleVariant.ETHIOPIAN
            ),
            prompt = "Your flying Dama (King) sits on 4. Execute the unstoppable diagonal sweep!",
            hint = "Fly down the main diagonal over 11 to square 18, then pivot sharply over 23 to 27.",
            solution = listOf(
                TrapStep(
                    expectedPlayerMove = "4x18x27",
                    forcedOpponentReply = null,
                    commentary = "Devastating Dama sweep! From square 4 the flying king slices across both wings in one turn."
                )
            ),
            conclusion = "Ethiopian flying kings command immense open diagonals. Keep your pieces clustered and never expose staggered pairs across a single long line."
        ),
        TrapPuzzle(
            id = "trap_et_zigzag_snap",
            title = "Abay Zig-Zag Snap",
            variant = RuleVariant.ETHIOPIAN,
            difficulty = DifficultyTier.FOUNDATION,
            motif = "Backward + Forward",
            playerColor = PlayerColor.DARK,
            initialBoard = BoardState.fromSetup(
                darkMen = listOf(19, 8, 12),
                lightMen = listOf(15, 14, 27, 30, 31),
                turn = PlayerColor.DARK,
                variant = RuleVariant.ETHIOPIAN
            ),
            prompt = "Black to move: spot the shocking backward-then-forward double jump!",
            hint = "Jump 19 backward over 15 to 10, then immediately swing forward over 14.",
            solution = listOf(
                TrapStep(
                    expectedPlayerMove = "19x10x17",
                    forcedOpponentReply = null,
                    commentary = "Classic Ethiopian zig-zag! Black strikes backward over 15, lands on 10, and swings forward over 14."
                )
            ),
            conclusion = "Never leave a piece directly behind an opponent expecting safety. Ethiopian Dama men capture backward just as fiercely as forward."
        ),
        TrapPuzzle(
            id = "trap_et_flying_skewer",
            title = "Gondar Diagonal Skewer",
            variant = RuleVariant.ETHIOPIAN,
            difficulty = DifficultyTier.INTERMEDIATE,
            motif = "Flying Dama",
            playerColor = PlayerColor.DARK,
            initialBoard = BoardState.fromSetup(
                darkKings = listOf(5),
                darkMen = listOf(10, 11),
                lightMen = listOf(14, 23, 28, 30),
                turn = PlayerColor.DARK,
                variant = RuleVariant.ETHIOPIAN
            ),
            prompt = "Black's flying Dama sits on 5. Sweep the long diagonal for a decisive double capture!",
            hint = "Vault over 14, pivot on square 18, and take 23 to finish on 27.",
            solution = listOf(
                TrapStep(
                    expectedPlayerMove = "5x18x27",
                    forcedOpponentReply = null,
                    commentary = "Magnificent sweep! Your flying Dama clears both 14 and 23 in a single dazzling turn."
                )
            ),
            conclusion = "Flying kings control entire diagonals like a bishop. Always guard pivot squares like 18 before leaving pieces aligned."
        ),
        TrapPuzzle(
            id = "trap_et_crossroads",
            title = "Crossroads Double Capture",
            variant = RuleVariant.ETHIOPIAN,
            difficulty = DifficultyTier.FOUNDATION,
            motif = "Forcing Pitch",
            playerColor = PlayerColor.DARK,
            initialBoard = BoardState.fromSetup(
                darkMen = listOf(7, 10, 14, 13, 19),
                lightMen = listOf(21, 22, 25, 29, 31),
                turn = PlayerColor.DARK,
                variant = RuleVariant.ETHIOPIAN
            ),
            prompt = "Black to move: trigger a decisive double jump along the wing!",
            hint = "Sacrifice 14-17 to pull White's defender from 21 onto 14, shielded by your piece on 7.",
            solution = listOf(
                TrapStep(
                    expectedPlayerMove = "14-17",
                    forcedOpponentReply = "21x14",
                    commentary = "White's jump 21x14 is strictly forced, setting up Black's lethal 10x17x26 double jump."
                ),
                TrapStep(
                    expectedPlayerMove = "10x17x26",
                    forcedOpponentReply = null,
                    commentary = "Black sweeps both 14 and 22 in a single turn and dominates the endgame."
                )
            ),
            conclusion = "Always scan for empty landing chains like 10 → 17 → 26. Once you spot the runway, look for a pitch to pull the enemy onto the first square."
        ),
        TrapPuzzle(
            id = "trap_et_bridge_break",
            title = "Lalibela Decoy Break",
            variant = RuleVariant.ETHIOPIAN,
            difficulty = DifficultyTier.INTERMEDIATE,
            motif = "Decoy & Crown",
            playerColor = PlayerColor.DARK,
            initialBoard = BoardState.fromSetup(
                darkMen = listOf(10, 14, 18, 9, 5),
                lightMen = listOf(21, 27, 30, 32),
                turn = PlayerColor.DARK,
                variant = RuleVariant.ETHIOPIAN
            ),
            prompt = "Black to move: drag White's defender off square 27 to break through!",
            hint = "Push 18-23 to force White's 27x18 recapture, then reclaim 23 with promotion threats.",
            solution = listOf(
                TrapStep(
                    expectedPlayerMove = "18-23",
                    forcedOpponentReply = "27x18",
                    commentary = "White is forced to jump 27x18, lining up directly under Black's piece on 14."
                ),
                TrapStep(
                    expectedPlayerMove = "14x23",
                    forcedOpponentReply = null,
                    commentary = "Clean recapture! Black owns square 23 and breaks open the highway to crown a flying Dama."
                )
            ),
            conclusion = "Trading down when you control the breakthrough square converts pressure into a race straight to the crownhead."
        ),
        TrapPuzzle(
            id = "trap_et_wanza_backjump",
            title = "Wanza Back-Jump Ambush",
            variant = RuleVariant.ETHIOPIAN,
            difficulty = DifficultyTier.MASTER,
            motif = "Backward Capture",
            playerColor = PlayerColor.DARK,
            initialBoard = BoardState.fromSetup(
                darkMen = listOf(18, 12, 7),
                lightMen = listOf(14, 15, 21, 28),
                turn = PlayerColor.DARK,
                variant = RuleVariant.ETHIOPIAN
            ),
            prompt = "Black to move: use your man's backward capture to dismantle White's center cleanly!",
            hint = "Check 18 jumping back over 14 onto square 9.",
            solution = listOf(
                TrapStep(
                    expectedPlayerMove = "18x9",
                    forcedOpponentReply = null,
                    commentary = "Sharp backward capture! Black removes 14 and escapes danger with strong momentum."
                )
            ),
            conclusion = "Ethiopian Dama rewards razor-sharp peripheral vision: men strike backward just as fiercely as forward, making central outposts dangerous."
        ),
        TrapPuzzle(
            id = "trap_et_back_check",
            title = "Shewa Back-Check",
            variant = RuleVariant.ETHIOPIAN,
            difficulty = DifficultyTier.MASTER,
            motif = "Backward Capture",
            playerColor = PlayerColor.DARK,
            initialBoard = BoardState.fromSetup(
                darkMen = listOf(19, 12, 8),
                lightMen = listOf(15, 22, 24, 30),
                turn = PlayerColor.DARK,
                variant = RuleVariant.ETHIOPIAN
            ),
            prompt = "Black to move: strike backward over the overextended White piece on 15.",
            hint = "Black's man on 19 can jump backward diagonally over 15 onto square 10.",
            solution = listOf(
                TrapStep(
                    expectedPlayerMove = "19x10",
                    forcedOpponentReply = null,
                    commentary = "Clean backward strike! Jumping 19 over 15 lands safely on 10, dismantling White's attack."
                )
            ),
            conclusion = "Keep rear defenders behind every forward outpost under Ethiopian Dama rules so you never hang a backward strike."
        )
    )

    fun openingsForGroup(group: OpeningStartGroup): List<OpeningLine> =
        openings.filter { it.startGroup == group }

    fun openingsFor(@Suppress("UNUSED_PARAMETER") variant: RuleVariant): List<OpeningLine> = openings

    fun trapsFor(@Suppress("UNUSED_PARAMETER") variant: RuleVariant): List<TrapPuzzle> = traps
}
