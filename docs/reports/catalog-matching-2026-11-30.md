# Firenet、Textage 与 BJM 曲库核对

2026-11-30 核对了 54 张 Wenhuo NC、HC、EXHC 表和 24 张 PPI AAA 表。78 张表的分组共列出 38,263 条记录，按曲目 ID 和谱面类型去重后有 1,845 首曲目、11,379 张谱面。[Firenet 官方目录](https://firenet.iidx.pro/analyzer/difficulty-tables/)

使用应用的匹配代码直接核对 Firenet 地力表和 Textage，按曲名、SP / DP、难度和星级关联了 11,373 / 11,379 张谱面，覆盖 1,844 / 1,845 首曲目。此次核对只加载了地力表列表和 Textage 快照。App 每日同步还会读取 Firenet 曲库中的曲师和曲名字段，用于同名消歧。官网列表未逐谱提供 NOTE 数。另用官方 SP★1 NC 导出文件核验了有 NOTE 数的 56 张谱面，56 张全部通过。App 同步接口返回 NOTE 数且 Textage 也有 NOTE 数时，二者必须相同才显示该项。

Textage 本次有 2,727 个曲目条目、17,683 张谱面。BJM 34 代曲库有 2,085 首，版本标记为 2026112600。同名的 SHOOTING STAR 按曲师消歧，小坂りゆ对应 10009，ReGLOSS 对应 33078。[Textage 曲库](https://textage.cc/score/) · [BJM 版本目录](https://assets.bjmania.com/mdb/ver.json)

## 已确认的处理方式

- **ちゅ、多様性。** 是删除曲。Textage 的 EPOLIS 条目标记为 `DELETED`，9 张谱面均能关联 Firenet 曲目 `31023`。详情保留删除曲标记和对应的地力评级。BJM 34 代快照缺少此曲，BJM 成绩保留在其来源中。雷达按 Firenet 对应谱面的接口返回值显示。[Textage 谱面](https://textage.cc/score/31/_chutayo.html)
- **CROSSROAD ～Left Story～**（Firenet 曲目 ID `14023`）是本次地力表核对中唯一未关联的曲目，涉及 SP、DP 各自的 NORMAL、HYPER、ANOTHER。Textage 记作 **CROSSROAD**。按已确认的方式保留各自来源，未新增手工别名。[Textage 谱面](https://textage.cc/score/14/crosroad.html)
- **其余未匹配条目** 均保留各自来源，暂不手工指定别名。BJM 的 **TUTORIAL**（ID `33333`）仅保留 BJM 条目，下列缺少 BJM 对应项的 Textage 曲目继续保留在 Textage 曲库中。

## Textage 尚无 BJM 对应项的完整清单

共 555 个 Textage 条目，其中 471 个标为删除曲，83 个仅见于家用版，1 个状态未知。下表包括前述的「ちゅ、多様性。」。同名曲的不同版本或来源按应用的曲目分组分别列出。

### 删除曲

| Textage 曲名 | 曲师 | 版本 |
| --- | --- | --- |
| [1989](https://textage.cc/score/5/1989.html) | Osamu Kubota | 5th style |
| [2 Player](https://textage.cc/score/25/2player.html) | maras k/marasy×kors k | CANNON BALLERS |
| [20,November](https://textage.cc/score/1/20nov1st.html) | dj nagureo | 1st style |
| [20,November](https://textage.cc/score/6/20novem.html) | dj nagureo | 6th style |
| [2002](https://textage.cc/score/7/2002.html) | tiger YAMATO | 7th style |
| [3!dolon Forc3](https://textage.cc/score/28/3idolonf.html) | 青龍×Eagle | BISTROVER |
| [5.8.8.](https://textage.cc/score/10/588.html) | dj nagureo | 10th style |
| [9 o'clocks](https://textage.cc/score/7/9oclocks.html) | SYMPHONIC DEFOGGERS | 7th style |
| [A New Morning](https://textage.cc/score/6/amorning.html) | Yukihiro Fukutomi | 6th style |
| [A Tale Hidden In The Abyss](https://textage.cc/score/26/atalehdn.html) | BEMANI Sound Team "person09" | Rootage |
| [A-JAX (3-WAY MIX)](https://textage.cc/score/10/a_jax.html) | Mr.T | 10th style |
| [Acidiva 303](https://textage.cc/score/25/acdva303.html) | ni-21 | CANNON BALLERS |
| [Affection](https://textage.cc/score/24/afection.html) | ni-21 | SINOBUZ |
| [AGAiN](https://textage.cc/score/26/again.html) | DJ NAGAI | Rootage |
| [ALIEN WORLD](https://textage.cc/score/8/alienwld.html) | PINK PONG | 8th style |
| [All is Wrecked](https://textage.cc/score/21/allwreck.html) | Destron | SPADA |
| [Almost Love](https://textage.cc/score/3/almostlv.html) | SILVA | 3rd style |
| [Amnolys](https://textage.cc/score/22/amnolys.html) | onoken | PENDUAL |
| [Angels & Demons](https://textage.cc/score/26/angeldmn.html) | 月代 彩 | Rootage |
| [anthracene](https://textage.cc/score/30/anthracn.html) | DJ Command (Eurobeat Union) | RESIDENT |
| [Artificial Impatience](https://textage.cc/score/3/artific.html) | SYMPHONIC DEFOGGERS | 3rd style |
| [Atröpøs](https://textage.cc/score/21/atropos.html) | sasakure.UK | SPADA |
| [ay carumba!!!!](https://textage.cc/score/13/ay_crmba.html) | teranoid&MC Natsack | DistorteD |
| [Back to the Dance Floor](https://textage.cc/score/11/backflr.html) | DJ SIMON | IIDX RED |
| [Be in my paradise](https://textage.cc/score/1/beinpara.html) | JJ COMPANY | 1st style |
| [Be Rock U (1998 burst style)](https://textage.cc/score/9/berock_u.html) | NAOKI | 9th style |
| [Beast mode](https://textage.cc/score/25/beastmod.html) | BEMANI Sound Team "TAG" | CANNON BALLERS |
| [Beat Machine](https://textage.cc/score/3/btmachn.html) | CRUNKY BOY Jr. | 3rd style |
| [Beautiful Days](https://textage.cc/score/6/btydays.html) | Fantastic Plastic Machine | 6th style |
| [been so long](https://textage.cc/score/1/bnsolong.html) | m-flo | 1st style |
| [Beginning of life](https://textage.cc/score/1/begin1st.html) | QUADRA | 1st style |
| [believe...?](https://textage.cc/score/11/believe_.html) | Nao Nakamura | IIDX RED |
| [Blown My Heart Away](https://textage.cc/score/8/blownmy.html) | good-cool feat. Jeff Coote | 8th style |
| [bluemoon](https://textage.cc/score/13/bluemoon.html) | 小野秀幸 | DistorteD |
| [Brahma](https://textage.cc/score/28/brahma.html) | m1dy | BISTROVER |
| [Brazilian Fire](https://textage.cc/score/17/brazfire.html) | Ben Franklin | SIRIUS |
| [Brazilian Rhyme](https://textage.cc/score/2/brazil.html) | Satoru Shionoya + Satoshi Tomiie | 2nd style |
| [BREAK OUT](https://textage.cc/score/13/breakout.html) | Remixed by Orange Lounge | DistorteD |
| [Breakin' Rules](https://textage.cc/score/28/brkrules.html) | BEMANI Sound Team "Sota Fujimori" | BISTROVER |
| [Breaking Dawn feat. NO+CHIN, AYANO](https://textage.cc/score/20/brk_dawn.html) | GUHROOVY | tricoro |
| [BREEDING](https://textage.cc/score/9/breeding.html) | SLAKE | 9th style |
| [BRILLIANT 2U](https://textage.cc/score/s/brill2u.html) | NAOKI | substream |
| [BRING HER DOWN](https://textage.cc/score/7/bringdjt.html) | AKIRA YAMAOKA | 7th style |
| [BURNING UP FOR YOU](https://textage.cc/score/7/burnup.html) | SARA | 7th style |
| [Cansei de S NIK](https://textage.cc/score/18/cansei.html) | PRASTIK DANCEFLOOR | Resort Anthem |
| [CAR OF YOUR DREAMS](https://textage.cc/score/11/cardream.html) | DAVE&NUAGE | IIDX RED |
| [celebrate](https://textage.cc/score/1/celebsub.html) | JJ COMPANY | 1st style |
| [celebrate](https://textage.cc/score/1/celeb4.html) | JJ COMPANY | 1st style |
| [Changes](https://textage.cc/score/10/change_q.html) | TaQ | 10th style |
| [CHARLOTTE](https://textage.cc/score/9/charlot.html) | Db.saka feat. Piasa | 9th style |
| [Chocolate Dancing](https://textage.cc/score/17/chocodan.html) | Yoche feat. Mayu | SIRIUS |
| [CHOO CHOO TRAIN (dnb mix)](https://textage.cc/score/10/choochoo.html) | SLAKE feat. MIKA | 10th style |
| [CLOUDY MUSIC](https://textage.cc/score/7/cloudy.html) | SLAKE | 7th style |
| [Cold Pulse](https://textage.cc/score/3/coldpls.html) | Quadra with DJ FX | 3rd style |
| [Come On](https://textage.cc/score/14/comeon.html) | John Robinson | GOLD |
| [Come With Me](https://textage.cc/score/5/comewith.html) | good-cool feat.Aundrea L.Hopkins | 5th style |
| [Comment te dire adieu](https://textage.cc/score/6/comment.html) | Orange Lounge | 6th style |
| [CONGA](https://textage.cc/score/4/conga.html) | good-cool feat.JP Miles | 4th style |
| [CONNECT-](https://textage.cc/score/28/connect_.html) | BEMANI Sound Team "Sota Fujimori" | BISTROVER |
| [COSMIC RAISE](https://textage.cc/score/10/cosmic.html) | Toshiji Katoh | 10th style |
| [Crazy K.I.N.O.](https://textage.cc/score/13/crz_kino.html) | Shoichiro Hirata | DistorteD |
| [DANCER](https://textage.cc/score/8/dancer.html) | DE VOL | 8th style |
| [Dancin' Into The Night](https://textage.cc/score/2/dancin.html) | good-cool | 2nd style |
| [Dark Fall](https://textage.cc/score/21/darkfall.html) | 黒龍 | SPADA |
| [Deadline](https://textage.cc/score/5/deadline.html) | Dutch Force | 5th style |
| [Deceive Your Insight](https://textage.cc/score/20/deceive.html) | Project B- | tricoro |
| [Deep Clear Eyes](https://textage.cc/score/1/deepeyes.html) | QUADRA | 1st style |
| [DENJIN AKATSUKINI TAORERU -SF PureAnalogSynth Mix-](https://textage.cc/score/17/denjinsf.html) | Remixed by Sota Fujimori | SIRIUS |
| [DIAMOND JACKAL](https://textage.cc/score/30/diajackl.html) | Akira Complex | RESIDENT |
| [DIAMOND JEALOUSY](https://textage.cc/score/4/diamond.html) | AKIRA YAMAOKA | 4th style |
| [Digital Skipper](https://textage.cc/score/26/dskipper.html) | BEMANI Sound Team "Expander" | Rootage |
| [DISAPPEAR feat. koyomin](https://textage.cc/score/24/disapear.html) | DJ Genki | SINOBUZ |
| [diving money](https://textage.cc/score/1/dvmny_gd.html) | QUADRA | 1st style |
| [Do you love me?](https://textage.cc/score/1/doyulvme.html) | reo-nagumo | 1st style |
| [Doigts de Fatima -ファティマの掌-](https://textage.cc/score/6/dfatima.html) | Osamu Kubota featuring Sizzle Ohtaka | 6th style |
| [Don't forget](https://textage.cc/score/10/dontfgt.html) | 中山 結衣 | 10th style |
| [Don't Stop The Music feat.森高千里](https://textage.cc/score/22/dstmusic.html) | tofubeats | PENDUAL |
| [DON'T WAKE ME FROM THE DREAM (2010 Summer Edition)](https://textage.cc/score/19/dontwake.html) | YOJI | Lincle |
| [dong-tepo no.1](https://textage.cc/score/2/dongtepo.html) | dj nagureo | 2nd style |
| [DREAM](https://textage.cc/score/3/dream.html) | SHIN Murayama feat. mari saito | 3rd style |
| [Dreamin Train](https://textage.cc/score/23/drmtrain.html) | DJ NAGAI feat. Ayumi Nomiya | copula |
| [Dreamin' Sun](https://textage.cc/score/9/dreamin.html) | Yu Takami | 9th style |
| [Dreaming Sweetness](https://textage.cc/score/14/drmsweet.html) | Auridy | GOLD |
| [Drivin'](https://textage.cc/score/8/drivin.html) | NAOKI feat. Paula Terry | 8th style |
| [Drop It](https://textage.cc/score/27/dropit.html) | Dazsta | HEROIC VERSE |
| [Drop on the floor](https://textage.cc/score/10/dropflr.html) | good-cool | 10th style |
| [Duration](https://textage.cc/score/27/duration.html) | 佐野電磁 | HEROIC VERSE |
| [DYNAMITE RAVE](https://textage.cc/score/3/dynamite.html) | NAOKI | 3rd style |
| [e-motion](https://textage.cc/score/1/emo1st.html) | e.o.s. | 1st style |
| [E.V CAFE](https://textage.cc/score/7/evcafe.html) | reo nagumo feat.hajime.y | 7th style |
| [earth-like planet](https://textage.cc/score/14/eth_like.html) | ELEKTEL | GOLD |
| [Echo Of Forever](https://textage.cc/score/20/echo_of.html) | kors k | tricoro |
| [ECHOES](https://textage.cc/score/9/echoes.html) | DRAGOON | 9th style |
| [ELECTRIC MASSIVE DIVER](https://textage.cc/score/18/emassive.html) | L.E.D.-G | Resort Anthem |
| [Electric Super Highway](https://textage.cc/score/19/ehighway.html) | MACHO ROBOT feat. nouvo nude | Lincle |
| [Empathetic](https://textage.cc/score/20/empatic.html) | Sota÷Des | tricoro |
| [END OF THE CENTURY](https://textage.cc/score/3/endofcen.html) | NO.9 | 3rd style |
| [Enjoy your life](https://textage.cc/score/13/enjoy_yl.html) | Mr.T plus H | DistorteD |
| [entrance](https://textage.cc/score/7/entrance.html) | Kobo project with Masa | 7th style |
| [esrev:eR](https://textage.cc/score/21/esrever.html) | TAG meets "eimy" | SPADA |
| [Estella](https://textage.cc/score/5/estella.html) | Osamu Kubota | 5th style |
| [EVO66](https://textage.cc/score/11/evo66.html) | WALL5 | IIDX RED |
| [EXCITE](https://textage.cc/score/27/excite.html) | Remixed by BEMANI Sound Team "HuΣeR feat.PON" | HEROIC VERSE |
| [EXTREMA PT. 2](https://textage.cc/score/18/extrema2.html) | Remo-con | Resort Anthem |
| [EZ DO DANCE](https://textage.cc/score/30/ezdodanc.html) | Remixed by kors k | RESIDENT |
| [FANTASY](https://textage.cc/score/4/fantasy.html) | ULTIMATE DUB | 4th style |
| [FESTA DO SOL](https://textage.cc/score/9/festa.html) | Mt.Circle | 9th style |
| [Final Count Down (MTO CRY BABY STYLE)](https://textage.cc/score/4/fcd.html) | dj TAKA feat. Jasmine | 4th style |
| [FIRE BALL](https://textage.cc/score/25/fireball.html) | BEMANI Sound Team "RACER-X" | CANNON BALLERS |
| [five fathoms (beatmaniaII special version)](https://textage.cc/score/3/fathoms.html) | EverythingButTheGirl | 3rd style |
| [Five Regrets](https://textage.cc/score/6/fivereg.html) | Osamu Kubota | 6th style |
| [Flash of love](https://textage.cc/score/5/flashof.html) | good-cool feat.Mickin'Tackin | 5th style |
| [Flowtation (Original Mix)](https://textage.cc/score/6/flowtat.html) | Vincent de Moor | 6th style |
| [FLUTE MAN](https://textage.cc/score/8/fluteman.html) | SPARKER | 8th style |
| [Foundation of our love](https://textage.cc/score/8/found.html) | dj TAKA feat.ASAKO | 8th style |
| [Fractal](https://textage.cc/score/20/fractal.html) | Sota Fujimori | tricoro |
| [FUNKTION](https://textage.cc/score/12/funktion.html) | ULTRAdoof | HAPPY SKY |
| [FUNKY BINGO PARADISE](https://textage.cc/score/8/fkbingo.html) | SAWASAKI YOSHIHIRO | 8th style |
| [Garden of Love](https://textage.cc/score/3/garden.html) | DJ Mazinger | 3rd style |
| [Get me in your sight](https://textage.cc/score/3/getsight.html) | SYMPHONIC DEFOGGERS | 3rd style |
| [Get on Beat](https://textage.cc/score/2/getonbt.html) | ON | 2nd style |
| [GET ON BEAT (WILD STYLE)](https://textage.cc/score/4/getwild.html) | Lion Musashi | 4th style |
| [Get Out](https://textage.cc/score/18/getout.html) | 壱岐尾彩花 | Resort Anthem |
| [GET READY!!](https://textage.cc/score/23/getready.html) | DJ Shimamura | copula |
| [GHOSTBUSTERS](https://textage.cc/score/14/gbusters.html) | Remixed by DJ Yoshitaka | GOLD |
| [GIRIGIRI DADDY](https://textage.cc/score/4/girigiri.html) | Shoichiro Hirata | 4th style |
| [Give Me A Sign](https://textage.cc/score/5/givesign.html) | Shoichiro Hirata feat."Red" | 5th style |
| [Give Me Your Love](https://textage.cc/score/21/giveyrlv.html) | 星野奏子 | SPADA |
| [Glitch Nerds](https://textage.cc/score/23/glinerds.html) | かめりあ | copula |
| [Gravity](https://textage.cc/score/7/gravity.html) | TaQ | 7th style |
| [HALF MOON](https://textage.cc/score/14/halfmoon.html) | Mutsuhiko Izumi | GOLD |
| [Hands Up feat. kradness BEMANI Sound Team "Sota Fujimori" Remix](https://textage.cc/score/28/handsupr.html) | BEMANI Sound Team "Sota Fujimori" | BISTROVER |
| [Hardcore Mania](https://textage.cc/score/18/hc_mania.html) | DJ Weaver | Resort Anthem |
| [HARMONY](https://textage.cc/score/11/harmony.html) | REGINA | IIDX RED |
| [Headache](https://textage.cc/score/2/headache.html) | good-cool | 2nd style |
| [HEARTBEAT](https://textage.cc/score/7/heartbt.html) | NATHALIE | 7th style |
| [HI SCHOOL DREAM](https://textage.cc/score/10/hischdrm.html) | PINK PONG | 10th style |
| [Hitch Hiker](https://textage.cc/score/2/hitch1.html) | good-cool | 2nd style |
| [Holy Snow](https://textage.cc/score/20/holysnow.html) | Mutsuhiko Izumi | tricoro |
| [Honey](https://textage.cc/score/9/honey.html) | good-cool | 9th style |
| [HONEY♂PUNCH](https://textage.cc/score/14/hnypunch.html) | 小阪りゆ | GOLD |
| [Horizons of Promise](https://textage.cc/score/27/hpromise.html) | BEMANI Sound Team "SPIRITUAL RIDE" | HEROIC VERSE |
| [Hormiga obrera](https://textage.cc/score/8/hormiga.html) | Shawn The Horny Master | 8th style |
| [HOT LIMIT](https://textage.cc/score/26/hotlimit.html) | Remixed by BEMANI Sound Team "HuΣeR feat.PON" | Rootage |
| [HOUSE NATION](https://textage.cc/score/16/house_na.html) | ravex | EMPRESS |
| [I can fly, I've got reason](https://textage.cc/score/9/icanfly.html) | Yu Takami | 9th style |
| [i feel...](https://textage.cc/score/7/i_feel.html) | AKIRA YAMAOKA | 7th style |
| [I'm Coming (2017 Version)](https://textage.cc/score/25/imcoming.html) | Pa's Lam System | CANNON BALLERS |
| [I'M FOR REAL](https://textage.cc/score/4/im4real.html) | SLAKE feat.JP Miles | 4th style |
| [I'm In Love Again](https://textage.cc/score/2/iminlove.html) | dj TAKA | 2nd style |
| [I'm In Love Again -DJ YOSHITAKA REMIX-](https://textage.cc/score/15/im4ctaka.html) | Remixed by DJ YOSHITAKA | DJ TROOPERS |
| [I'm In Love Again -Y&Co. EURO MIX-](https://textage.cc/score/9/imin_r.html) | dj TAKA Remixed by Y&Co. | 9th style |
| [I.C.F.5800](https://textage.cc/score/8/icf5800.html) | Reo Nagumo feat. Mayumi Shizawa | 8th style |
| [iFUTURELIST](https://textage.cc/score/13/ifuture.html) | AKIRA YAMAOKA | DistorteD |
| [IIDX](https://textage.cc/score/5/iidx.html) | DJ SIMON | 5th style |
| [ILAYZA](https://textage.cc/score/29/ilayza.html) | BEMANI Sound Team "TAG" | CastHour |
| [Immortal](https://textage.cc/score/21/immortal.html) | DJ NAGAI | SPADA |
| [INFINITE PRAYER](https://textage.cc/score/4/infinite.html) | L.E.D. feat. GORO | 4th style |
| [INJECTION OF LOVE](https://textage.cc/score/11/inject.html) | 新谷あきら | IIDX RED |
| [INSERTiON](https://textage.cc/score/5/insert.html) | NAOKI underground | 5th style |
| [Into The Sunlight](https://textage.cc/score/19/into_sun.html) | kobo feat. RIO | Lincle |
| [into the world](https://textage.cc/score/1/intworld.html) | QUADRA | 1st style |
| [IS THIS LOVE?](https://textage.cc/score/3/isthis.html) | Asuka.M | 3rd style |
| [JAM](https://textage.cc/score/10/jam.html) | TAKA with Junpei & 三上 | 10th style |
| [jam jam reggae](https://textage.cc/score/1/jamregae.html) | Jam Master'73 | 1st style |
| [Jetcoaster Windy](https://textage.cc/score/27/jetwindy.html) | BEMANI Sound Team "dj TAKA" feat.のの | HEROIC VERSE |
| [JEWELLERY STORM](https://textage.cc/score/16/jewelstm.html) | L.E.D.-G fw.Eriko Tanzawa | EMPRESS |
| [JIVE INTO THE NIGHT](https://textage.cc/score/4/jive.html) | CYDNEY | 4th style |
| [JOURNEY TO "FANTASICA" (IIDX LIMITED)](https://textage.cc/score/15/journey2.html) | S.S.D.FANTASICA feat. EMI with ARATA | DJ TROOPERS |
| [Junglist King](https://textage.cc/score/2/junglist.html) | Hirofumi Asamoto (ram jam world) | 2nd style |
| [Junglist King (LONG)](https://textage.cc/score/2/junglong.html) | Hirofumi Asamoto (ram jam world) | 2nd style |
| [JUST DO IT](https://textage.cc/score/6/justdoit.html) | NIKI | 6th style |
| [Kecak](https://textage.cc/score/11/kecak.html) | John Robinson | IIDX RED |
| [KING OF GROOVE](https://textage.cc/score/11/kingrove.html) | DJ 19 | IIDX RED |
| [Kiss me all night long](https://textage.cc/score/5/kissme.html) | NAOKI J-STYLE feat.MIU | 5th style |
| [KI・SE・KI (IIDX RED EDIT)](https://textage.cc/score/11/kiseki.html) | BeForU | IIDX RED |
| [L.O.T. (Love Or Truth)](https://textage.cc/score/3/lot.html) | m-flo | 3rd style |
| [LA FESTA LA VITA!!](https://textage.cc/score/21/lafesta.html) | GUHROOVY | SPADA |
| [La Mar](https://textage.cc/score/18/la_mar.html) | seiya-murai feat.David Solanes Venzala | Resort Anthem |
| [Legendary Treasures](https://textage.cc/score/29/legendtr.html) | BEMANI Sound Team "劇団レコード" | CastHour |
| [Les filles balancent](https://textage.cc/score/11/lesfill.html) | Orange Lounge | IIDX RED |
| [LET THE BEAT HIT EM! BASS MIX](https://textage.cc/score/2/letbtem.html) | STONE BROS. | 2nd style |
| [Let's Bounce !!](https://textage.cc/score/25/ltbounce.html) | BEMANI Sound Team "Sota F." | CANNON BALLERS |
| [Let's run](https://textage.cc/score/10/letsrun.html) | Mitsuto Suzuki | 10th style |
| [Let's say Hello!](https://textage.cc/score/9/lethello.html) | Takuma Saiki | 9th style |
| [Let's talk it over](https://textage.cc/score/3/letstalk.html) | SHIN Murayama feat. Argie Phine | 3rd style |
| [LIFE SCROLLING](https://textage.cc/score/18/life_scr.html) | HIROSHI WATANABE | Resort Anthem |
| [Light My Fire](https://textage.cc/score/22/litefire.html) | GUHROOVY feat. NO+CHIN | PENDUAL |
| [LIGHTS ft. EVO+](https://textage.cc/score/25/lits_evo.html) | lapix | CANNON BALLERS |
| [LIKE A VAMPIRE](https://textage.cc/score/28/likevamp.html) | koyomi,星野奏子 by BEMANI Sound Team "TAKA" | BISTROVER |
| [LIMITED](https://textage.cc/score/10/limited.html) | SLAKE | 10th style |
| [listen to yourself](https://textage.cc/score/11/listento.html) | Tetsuya Uchida | IIDX RED |
| [Listen up](https://textage.cc/score/12/listenup.html) | Mitsuto Suzuki | HAPPY SKY |
| [London Affairs Beckoned With Money Loved By Yellow Papers.](https://textage.cc/score/17/london.html) | Paddington Private Detective | SIRIUS |
| [Look To The Sky (cyber True Color)](https://textage.cc/score/13/looksky.html) | Sota Fujimori | DistorteD |
| [LOVE GENERATION](https://textage.cc/score/7/lovegene.html) | SUZY LAZY | 7th style |
| [LOVE IS DREAMINESS](https://textage.cc/score/6/lvdream.html) | L.E.D.-G VS GUHROOVY fw/asuka | 6th style |
| [LOVE IS DROWING](https://textage.cc/score/9/lovedrow.html) | SLAKE feat.EMIKO | 9th style |
| [LOVE SO GROOVY](https://textage.cc/score/1/lvgroovy.html) | LOVEMINTS | 1st style |
| [Love♥km](https://textage.cc/score/18/love_km.html) | dj TAKA feat. REN | Resort Anthem |
| [lovin' you](https://textage.cc/score/2/lovinyou.html) | MONDAY MICHIRU | 2nd style |
| [LOW](https://textage.cc/score/10/low.html) | RAM | 10th style |
| [Ludus In Tenebris](https://textage.cc/score/22/ludus_in.html) | Akhuta | PENDUAL |
| [Luna Plena](https://textage.cc/score/30/lunaplna.html) | アオワイファイ | RESIDENT |
| [LUV TO ME (UCCHIE'S EDITION)](https://textage.cc/score/4/luvuchi.html) | tiger YAMATO | 4th style |
| [M-02stp.ver.1.01](https://textage.cc/score/6/m02stp.html) | Shoichiro Hirata | 6th style |
| [m1dy Dynamic](https://textage.cc/score/23/m1dydyna.html) | m1dy | copula |
| [m1dy Festival](https://textage.cc/score/22/m1dy_fes.html) | m1dy | PENDUAL |
| [Make Your Move](https://textage.cc/score/3/makemove.html) | good-cool feat. JP Miles | 3rd style |
| [Marmalade Reverie](https://textage.cc/score/7/marm_rev.html) | Orange Lounge | 7th style |
| [Mars beach](https://textage.cc/score/28/mrsbeach.html) | さよひめぼう | BISTROVER |
| [mathematical good-bye](https://textage.cc/score/30/mathe_gb.html) | 三代目 ADULTIC TEACHERS feat. BEMANI Sound Team "スコーピオン志村" | RESIDENT |
| [Melody Life](https://textage.cc/score/13/melolife.html) | Noria | DistorteD |
| [Melt in my arms](https://textage.cc/score/1/meltarms.html) | Honey P feat. Asuka.M | 1st style |
| [Mira](https://textage.cc/score/25/mira.html) | Akhuta | CANNON BALLERS |
| [Mirrorball Satellite 2012](https://textage.cc/score/2/mirrball.html) | m-flo | 2nd style |
| [MIRU key way](https://textage.cc/score/17/miru_key.html) | Jacca PoP | SIRIUS |
| [Mobo★Moga](https://textage.cc/score/5/mobomoga.html) | Orange Lounge | 5th style |
| [more deep (ver2.1)](https://textage.cc/score/7/moredeep.html) | Togo project feat.Sana | 7th style |
| [More Move](https://textage.cc/score/11/moremove.html) | T-Hirono feat.PAULINHO | IIDX RED |
| [morning prayer](https://textage.cc/score/2/m_prayer.html) | SILVA | 2nd style |
| [morning prayer](https://textage.cc/score/2/m_prayr3.html) | SILVA | 2nd style |
| [Move Me](https://textage.cc/score/11/moveme.html) | good-cool feat. Raj Ramayya | IIDX RED |
| [Move UR Body](https://textage.cc/score/30/moveurbd.html) | nora2r | RESIDENT |
| [MY FUTURE](https://textage.cc/score/16/myfuture.html) | PINK PONG | EMPRESS |
| [My Only Shining Star](https://textage.cc/score/14/myonly.html) | NAOKI feat. Becky Lucinda | GOLD |
| [Mysterious Time](https://textage.cc/score/17/mys_time.html) | Y&Co. | SIRIUS |
| [NaHaNaHa vs. Gattchoon Battle](https://textage.cc/score/s/nahanaha.html) | DJ Senda & Tiny-K | substream |
| [Nasty!](https://textage.cc/score/4/nasty.html) | Baby Weapon feat. Asuka.M | 4th style |
| [never let you down](https://textage.cc/score/3/nvrdown.html) | good-cool feat. JP Miles | 3rd style |
| [Never Look Back](https://textage.cc/score/7/nvrlook.html) | DuMonde | 7th style |
| [New York](https://textage.cc/score/7/newyork.html) | Fuzita Blender | 7th style |
| [NEW YORK CITY BOY](https://textage.cc/score/4/nycity.html) | GUY THOMAS | 4th style |
| [NIGHT FLIGHT TO TOKYO](https://textage.cc/score/11/nitokyo.html) | MATT LAND | IIDX RED |
| [NIGHT OF FIRE](https://textage.cc/score/6/nightof.html) | NIKO | 6th style |
| [NO DOUBT GET LOUD](https://textage.cc/score/10/nodoubt.html) | ASLETICS | 10th style |
| [NORTH](https://textage.cc/score/4/north.html) | WALL5 | 4th style |
| [Nothing Ain't Stoppin' Us](https://textage.cc/score/4/nothing.html) | Shoichiro Hirata | 4th style |
| [Now and Forever](https://textage.cc/score/15/now4ever.html) | StripE vs MUNETICA feat.ARISA | DJ TROOPERS |
| [NRG STAR '86 feat. 大山愛未](https://textage.cc/score/27/nrgstr86.html) | Y&Co. | HEROIC VERSE |
| [Ohayo!](https://textage.cc/score/27/ohayo.html) | KSUKE | HEROIC VERSE |
| [On My Wings (Hardstyle IIDX)](https://textage.cc/score/22/onmywing.html) | kors k | PENDUAL |
| [ON THE TUBE](https://textage.cc/score/11/on_tube.html) | Q'HEY | IIDX RED |
| [One of A Kind](https://textage.cc/score/17/one_kind.html) | Crystal Begley | SIRIUS |
| [Our Song](https://textage.cc/score/16/our_song.html) | Shinich Osawa | EMPRESS |
| [OUTER LIMITS](https://textage.cc/score/8/outlmt16.html) | L.E.D.-G | 8th style |
| [OUTER LIMITS ALTERNATIVE](https://textage.cc/score/23/outeralt.html) | L.E.D.-G | copula |
| [OVER THE CLOUDS](https://textage.cc/score/5/ovcloud.html) | Lala Moore | 5th style |
| [OVER THE CLOUDS -Flying Grind mix-](https://textage.cc/score/9/ovcloudr.html) | Lala Moore Remixed by Flying Grind | 9th style |
| [OVERDOSER](https://textage.cc/score/1/ovdoser.html) | MIRAK | 1st style |
| [Panorama](https://textage.cc/score/2/panorama.html) | Hirofumi Asamoto(jam jam world) | 2nd style |
| [PARAPARA PARADISE](https://textage.cc/score/6/ppprdise.html) | DOMINO | 6th style |
| [Parasite World](https://textage.cc/score/13/parasite.html) | TЁЯRA underground | DistorteD |
| [Particle Arts](https://textage.cc/score/26/ptclarts.html) | Virtual Self | Rootage |
| [Party Starter](https://textage.cc/score/28/ptystart.html) | ARM (IOSYS) × cotowari ft. anporin | BISTROVER |
| [PATRIOTISM](https://textage.cc/score/12/patriot.html) | kobo | HAPPY SKY |
| [patsenner](https://textage.cc/score/1/patsen4.html) | dj nagureo | 1st style |
| [Peng-Ging Sky High!!](https://textage.cc/score/30/pengging.html) | moimoi + BEMANI Sound Team "S-C-U" | RESIDENT |
| [PentaCube Gt. (RX-Ver.S.P.L.)](https://textage.cc/score/19/penta_cb.html) | 高田雅史 | Lincle |
| [perfect free](https://textage.cc/score/1/perfect1.html) | nite system | 1st style |
| [PERFECTWORLD](https://textage.cc/score/11/perworld.html) | N.A.R.D feat masayo | IIDX RED |
| [PLATONIC-XXX](https://textage.cc/score/10/platxxx.html) | platoniX(RB style) | 10th style |
| [Play back hate you](https://textage.cc/score/14/playback.html) | AKIRA YAMAOKA | GOLD |
| [Playball](https://textage.cc/score/28/playball.html) | sanodg | BISTROVER |
| [Please Welcome Mr.C](https://textage.cc/score/26/pls_mr_c.html) | C-Show | Rootage |
| [POP TEAM EPIC (kors k Remix)](https://textage.cc/score/27/popteamk.html) | 上坂すみれ | HEROIC VERSE |
| [portal](https://textage.cc/score/20/portal.html) | 猫叉Master+ | tricoro |
| [POWER DREAM](https://textage.cc/score/9/powerdrm.html) | PINK PONG | 9th style |
| [Prelude](https://textage.cc/score/9/prelude.html) | NAOKI underground | 9th style |
| [Pretty Punisher](https://textage.cc/score/13/pre_puni.html) | baby weapon feat. asuka.m | DistorteD |
| [Prince on a star](https://textage.cc/score/1/prince.html) | SPIRITUAL RIDE | 1st style |
| [PSYCHE PLANET-GT](https://textage.cc/score/16/psychegt.html) | Remixed by L.E.D. | EMPRESS |
| [Punching Down (IIDX Mix)](https://textage.cc/score/27/punchdwn.html) | Masayoshi Iimori | HEROIC VERSE |
| [Queen's Jamaica (astria mix)](https://textage.cc/score/1/qjamaica.html) | Crunky Boy featuring Muhammad | 1st style |
| [R2](https://textage.cc/score/10/r2.html) | tiger YAMATO | 10th style |
| [radius](https://textage.cc/score/15/radius.html) | yasuhiro abe | DJ TROOPERS |
| [Raise your hands](https://textage.cc/score/18/raisehnd.html) | Keiichi Ueno feat. RIISA | Resort Anthem |
| [Rave lithosphere](https://textage.cc/score/27/ravelith.html) | Sampling Masters MEGA | HEROIC VERSE |
| [Rave Saves You feat. Cardz (Exclusive IIDX Mix)](https://textage.cc/score/22/ravesave.html) | REMO-CON | PENDUAL |
| [Re:Story](https://textage.cc/score/26/re_story.html) | ももいろクローバーZ | Rootage |
| [Ready To Rockit Blues](https://textage.cc/score/10/rockit.html) | SLAKE | 10th style |
| [Ready To Rockit Blues](https://textage.cc/score/10/rockit_t.html) | SLAKE | 10th style |
| [REAL LOVE](https://textage.cc/score/6/reallove.html) | MAZIK K. | 6th style |
| [Red Nikita](https://textage.cc/score/8/rnikita.html) | Osamu Kubota | 8th style |
| [Red Rocket Rising](https://textage.cc/score/14/rrrising.html) | BeForU | GOLD |
| [REMEMBER ME](https://textage.cc/score/7/remem_m.html) | LESLIE PARRISH | 7th style |
| [Remember You](https://textage.cc/score/5/remem_u.html) | NAOKI feat.Julie | 5th style |
| [Rest my mind](https://textage.cc/score/4/restmind.html) | dj nagureo feat. Doublecheese | 4th style |
| [Ride To The Core](https://textage.cc/score/23/ridecore.html) | GUHROOVY feat NO+CHIN & Yuki | copula |
| [Right Now](https://textage.cc/score/3/rightnow.html) | atomic kitten | 3rd style |
| [Rise Circuit](https://textage.cc/score/25/rcircuit.html) | COSIO | CANNON BALLERS |
| [RISING FIRE HAWK](https://textage.cc/score/24/risehawk.html) | L.E.D.-G | SINOBUZ |
| [ROCK ME NOW](https://textage.cc/score/15/rokmenow.html) | GUHROOVY fw. NO+CHIN | DJ TROOPERS |
| [ROK DA WORLD](https://textage.cc/score/11/rokworld.html) | DJ TOMO | IIDX RED |
| [ROMEO&JULIET](https://textage.cc/score/6/romeo.html) | LOLITA | 6th style |
| [ROZA DE ANDALUCIA](https://textage.cc/score/26/rozaanda.html) | SOUND HOLIC Vs. T.Kakuta feat. Nana Takahashi | Rootage |
| [Rub-a Dub-a](https://textage.cc/score/28/rubaduba.html) | kors k | BISTROVER |
| [R壱萬](https://textage.cc/score/4/r10k.html) | tiger YAMATO | 4th style |
| [S.O.S.](https://textage.cc/score/2/sos2nd.html) | DR.BOMBAY | 2nd style |
| [S.O.S. (THE TIGER TOOK MY FAMILY)](https://textage.cc/score/3/sos3rd.html) | DR.JEKYLL | 3rd style |
| [Salamander Beat Crush mix](https://textage.cc/score/1/salaman.html) | NITE SYSTEM | 1st style |
| [SAMBA DE JANEIRO](https://textage.cc/score/13/samba_de.html) | Remixed by Lion MUSASHI | DistorteD |
| [SANA MOLLETTE NE ENTE](https://textage.cc/score/4/sanamol.html) | Togo Project feat. Sana | 4th style |
| [sanctus](https://textage.cc/score/4/sanctus.html) | Osamu Kubota | 4th style |
| [Scandal](https://textage.cc/score/28/scandal.html) | Osamu Kubota | BISTROVER |
| [scherzo](https://textage.cc/score/10/scherzo.html) | Osamu Kubota | 10th style |
| [SCREAM THE LIFE FEAT.KYONO](https://textage.cc/score/24/scrmlife.html) | DJ BAKU | SINOBUZ |
| [Scripted Connection⇒](https://textage.cc/score/12/scripted.html) | DJ MURASAME | HAPPY SKY |
| [Scripted Connection⇒ long mix](https://textage.cc/score/12/script_l.html) | DJ MURASAME | HAPPY SKY |
| [Second Style (Hip Hop Paradise)](https://textage.cc/score/2/second.html) | dj TAKA & DAY BREAKERS | 2nd style |
| [Secret Tale](https://textage.cc/score/7/secret.html) | dj nagureo feat.asuka.m | 7th style |
| [SEITEN NO TERIYAKI](https://textage.cc/score/23/sei_teri.html) | Kobaryo | copula |
| [Seize the Day](https://textage.cc/score/24/seizeday.html) | DJ'TEKINA//SOMETHING feat.yuyoyuppe | SINOBUZ |
| [Sellout](https://textage.cc/score/27/sellout.html) | banvox | HEROIC VERSE |
| [Sense](https://textage.cc/score/3/sense.html) | good-cool | 3rd style |
| [Serious?](https://textage.cc/score/26/serious.html) | KSUKE | Rootage |
| [Session 12 -Esther-](https://textage.cc/score/19/sesion12.html) | PRASTIK DANCEFLOOR | Lincle |
| [SEXYSEXYCHEVY](https://textage.cc/score/12/sexysexy.html) | MATALLY | HAPPY SKY |
| [Shades of Grey](https://textage.cc/score/15/shadesof.html) | Fracus | DJ TROOPERS |
| [Shake](https://textage.cc/score/2/shake.html) | double | 2nd style |
| [Shakin'31](https://textage.cc/score/10/shakin31.html) | DJ Remo-con | 10th style |
| [Shattered control](https://textage.cc/score/21/shatterd.html) | Vivian | SPADA |
| [SHIFT](https://textage.cc/score/15/shift.html) | AKIRA YAMAOKA | DJ TROOPERS |
| [Shine On](https://textage.cc/score/2/shineon.html) | Shorai | 2nd style |
| [Shoot'Em All](https://textage.cc/score/24/shoot_em.html) | Manabu Namiki | SINOBUZ |
| [SHOX](https://textage.cc/score/0/shox5.html) | RAM | Consumer only |
| [Sidechained Threats](https://textage.cc/score/26/sidchain.html) | sanodg | Rootage |
| [SIGMA](https://textage.cc/score/26/sigma.html) | BEMANI Sound Team "Mutsuhiko Izumi" | Rootage |
| [Silhoette of My Mind](https://textage.cc/score/6/silhoet.html) | ReR | 6th style |
| [Six String Proof](https://textage.cc/score/26/sixproof.html) | BEMANI Sound Team "Yvya × Mutsuhiko Izumi" | Rootage |
| [ska a go go](https://textage.cc/score/1/skaagogo.html) | THE BALD HEADS | 1st style |
| [SKIN](https://textage.cc/score/3/skin.html) | CHARLOTTE | 3rd style |
| [Skreaming for Salvation](https://textage.cc/score/29/skrmsalv.html) | RoughSkreamZ | CastHour |
| [Small clone](https://textage.cc/score/8/smlclone.html) | Yu Takami | 8th style |
| [Small Waves](https://textage.cc/score/4/smallwav.html) | dj TAKA | 4th style |
| [Smell Like This](https://textage.cc/score/10/smell.html) | Y&Co. | 10th style |
| [Smoke](https://textage.cc/score/8/smoke.html) | Aya | 8th style |
| [Smug Face -どうだ、オレの生き様は- (ONLY ONE EDITION)](https://textage.cc/score/21/smugface.html) | SUPER STAR 満-MITSURU- | SPADA |
| [So Punky](https://textage.cc/score/28/sopunky.html) | Y&Co. feat. 大山愛未 | BISTROVER |
| [So Real](https://textage.cc/score/14/soreal.html) | Y&Co. feat.mioco | GOLD |
| [SOFT LANDING ON THE BODY](https://textage.cc/score/2/soflan.html) | DJ SIMON | 2nd style |
| [soldier's waltz](https://textage.cc/score/15/solwlz27.html) | DAJI | DJ TROOPERS |
| [SOLID GOLD](https://textage.cc/score/7/solid_g.html) | DUSTY | 7th style |
| [Sometimes feat. Kanae Asaba](https://textage.cc/score/22/somtimes.html) | Y&Co. | PENDUAL |
| [Son, not gabba now](https://textage.cc/score/25/songabba.html) | Y&Co. | CANNON BALLERS |
| [SPARK !](https://textage.cc/score/12/spark.html) | SILVER FOX PRODUCTIONS feat.星野奏子 | HAPPY SKY |
| [SPARK ! -essential RMX-](https://textage.cc/score/17/spark_r.html) | Remixed by dj TAKA VS PINK PONG | SIRIUS |
| [Special energy](https://textage.cc/score/1/spen_dd.html) | DJ FX | 1st style |
| [SPEED](https://textage.cc/score/25/speed.html) | BEMANI Sound Team "Mutsuhiko Izumi" | CANNON BALLERS |
| [SPEED TRANCE MACH 3](https://textage.cc/score/8/stmach3.html) | SAWASAKI YOSHIHIRO | 8th style |
| [Spinning Around](https://textage.cc/score/20/spinning.html) | Dirty Androids | tricoro |
| [Spooky](https://textage.cc/score/7/spooky.html) | good-cool | 7th style |
| [SPRING RAIN (LLUVIA DE PRIMAVERA)](https://textage.cc/score/13/spr_rain.html) | Remixed by DJ YOSHITAKA | DistorteD |
| [STAR DREAM](https://textage.cc/score/8/stardrm.html) | PINK PONG | 8th style |
| [Starry Night](https://textage.cc/score/26/starrynt.html) | Massive New Krew feat.松平なな | Rootage |
| [STARS☆☆☆ (Re-tuned by HΛL)-IIDX EDITION-](https://textage.cc/score/14/stars_rt.html) | TЁЯRA | GOLD |
| [Stella Sinistra](https://textage.cc/score/21/sinistra.html) | Akhuta Philharmonic Orchestra | SPADA |
| [Stick Around](https://textage.cc/score/8/stick.html) | Megu with Scotty D. | 8th style |
| [subtractive](https://textage.cc/score/22/subtract.html) | Expander | PENDUAL |
| [Summer](https://textage.cc/score/24/summerbx.html) | banvox | SINOBUZ |
| [SUNLiGHT (IIDX Mix)](https://textage.cc/score/25/sunlight.html) | 日龍 | CANNON BALLERS |
| [Sunrise](https://textage.cc/score/17/sunrise.html) | good-cool ft. KOЯO | SIRIUS |
| [Survival Games](https://textage.cc/score/18/surgames.html) | VENUS | Resort Anthem |
| [Sweet Clapper](https://textage.cc/score/24/sclapper.html) | livetune+ | SINOBUZ |
| [tablets](https://textage.cc/score/5/tablets.html) | sampling masters MEGA | 5th style |
| [TAKE ON ME](https://textage.cc/score/3/takeonme.html) | ANGELA | 3rd style |
| [tant pis pour toi](https://textage.cc/score/12/tant_pis.html) | AKIRA YAMAOKA | HAPPY SKY |
| [Tell Me More…](https://textage.cc/score/11/tellme.html) | Togo-chef feat.朝比奈亜希 | IIDX RED |
| [TEXTURE](https://textage.cc/score/11/texture.html) | SLAKE | IIDX RED |
| [The Beauty Of Silence](https://textage.cc/score/7/tsilence.html) | Svenson & Gielen | 7th style |
| [THE BIG VOYAGER -INFINITE PRAYER REINTERPRETATION-](https://textage.cc/score/5/tvoyager.html) | L.E.D. | 5th style |
| [The Biggest Roaster](https://textage.cc/score/9/t_roast.html) | D.J.Spugna | 9th style |
| [The end of my spiritually](https://textage.cc/score/9/t_mysprt.html) | EeL | 9th style |
| [The Revolution (VIP Mix)](https://textage.cc/score/25/trevovip.html) | Scott Brown & M-Project | CANNON BALLERS |
| [The Rhyme Brokers](https://textage.cc/score/1/therhyme.html) | m-flo | 1st style |
| [The Sealer ～ア・ミリアとミリアの民～](https://textage.cc/score/26/t_sealer.html) | Zektbach | Rootage |
| [The Sound Of Goodbye](https://textage.cc/score/7/tgoodbye.html) | Armin van Buuren Presents: Perpetuous Dreamer | 7th style |
| [The Theme from "Flo-jack"](https://textage.cc/score/1/tflojack.html) | m-flo | 1st style |
| [Think of me](https://textage.cc/score/10/thinkof.html) | good-cool feat. Sana | 10th style |
| [tiger yamato](https://textage.cc/score/13/tgyamato.html) | tiger YAMATO | DistorteD |
| [Time is money](https://textage.cc/score/5/timoney.html) | good-cool | 5th style |
| [To my star](https://textage.cc/score/20/tomystar.html) | 星野奏子 | tricoro |
| [To the Future](https://textage.cc/score/17/tofuture.html) | seiya-murai | SIRIUS |
| [To The Paradise](https://textage.cc/score/23/toprdise.html) | DJ Genki feat. SHIN from HYPERNOVA | copula |
| [TOE JAM](https://textage.cc/score/12/toejam.html) | BIG IDEA | HAPPY SKY |
| [TOMORROW](https://textage.cc/score/28/tmrwknsb.html) | Remixed by まろん feat. ricono | BISTROVER |
| [Tonight?](https://textage.cc/score/13/tonight.html) | dj REMO-CON | DistorteD |
| [Tp-RZ](https://textage.cc/score/20/tp_rz.html) | CAPACITY GATE | tricoro |
| [Transport](https://textage.cc/score/23/transprt.html) | Sota Fujimori | copula |
| [TRIBAL MASTER](https://textage.cc/score/8/tribal.html) | NAPAKICK | 8th style |
| [tripping contact](https://textage.cc/score/13/tripping.html) | kors k vs teranoid | DistorteD |
| [Trust -MATERIAL ver- (IIDX Edition)](https://textage.cc/score/19/trust2dx.html) | Tatsh feat. ヨーコ | Lincle |
| [Twin Bee (Generation X)](https://textage.cc/score/4/twinbee.html) | FinalOffset | 4th style |
| [Two DAYS OF LOVE](https://textage.cc/score/9/twodays.html) | tiger YAMATO with マイク吉川 feat. ma-sa | 9th style |
| [u gotta groove -extend joy style-](https://textage.cc/score/9/ugotta_r.html) | dj nagureo Remixed by Mr.T | 9th style |
| [U.S.A.](https://textage.cc/score/26/usa.html) | Remixed by BEMANI Sound Team "PHQUASE feat.TRANDER Jr." | Rootage |
| [Ubiquitous Fantastic Ride](https://textage.cc/score/13/ubiquits.html) | ELEKTEL | DistorteD |
| [ULTRA HIGH-HEELS](https://textage.cc/score/4/ultrahh.html) | dj TAKA feat.ANGEL | 4th style |
| [Under Construction](https://textage.cc/score/4/undercon.html) | good-cool | 4th style |
| [V35](https://textage.cc/score/8/v35.html) | tiger YAMATO | 8th style |
| [Vienna](https://textage.cc/score/4/vienna.html) | Osamu Kubota | 4th style |
| [VIRTUAL MIND](https://textage.cc/score/5/virtual.html) | Brian Morris feat.Thomas | 5th style |
| [Votania Beat](https://textage.cc/score/29/votaniab.html) | まろん vs. ビートまりお | CastHour |
| [VOX RUSH](https://textage.cc/score/25/vox_rush.html) | 青龍×sampling masters MEGA & sampling masters AYA | CANNON BALLERS |
| [VR - Virtual Reality (prod.by Snail's House)](https://textage.cc/score/29/vr_kmnz.html) | KMNZ | CastHour |
| [WANNA TELL THAT WORD](https://textage.cc/score/9/wannatel.html) | SADA | 9th style |
| [WE LOVE SHONAN](https://textage.cc/score/18/weshonan.html) | Studio Bongo Mango feat. Likkle Mai | Resort Anthem |
| [Wheel of Journey](https://textage.cc/score/23/wheeljny.html) | Vivian | copula |
| [Winning Eleven9 Theme (IIDX EDITION)](https://textage.cc/score/13/win11_9.html) | Sota Fujimori | DistorteD |
| [wish](https://textage.cc/score/13/wish.html) | DJ Yoshitaka feat.杉村ことみ | DistorteD |
| [with me...](https://textage.cc/score/17/withme_.html) | Sota Fujimori feat.Kemy | SIRIUS |
| [WOBBLE IMPACT](https://textage.cc/score/21/wobbleip.html) | Sota Fujimori | SPADA |
| [Won(*3*)Chu KissMe!](https://textage.cc/score/26/won_chu.html) | Remixed by BEMANI Sound Team "L.E.D." & IOSYS | Rootage |
| [Wow Wow 70's](https://textage.cc/score/6/wow70.html) | sampling masters AYA | 6th style |
| [X-rated](https://textage.cc/score/14/x_rated.html) | SADA | GOLD |
| [Y31](https://textage.cc/score/6/y31.html) | tiger YAMATO | 6th style |
| [Yabis Starlight](https://textage.cc/score/14/yabis_sl.html) | DAJI | GOLD |
| [YELLOW FROG from Steel Chronicle](https://textage.cc/score/20/ylw_frog.html) | 劇団レコード | tricoro |
| [YESTERDAY](https://textage.cc/score/6/yester.html) | CHERRY | 6th style |
| [YOU MAKE ME](https://textage.cc/score/1/yumakeme.html) | MONDAY MICHIRU | 1st style |
| [You Were The One](https://textage.cc/score/18/youwere1.html) | good-cool ft. Brenda Vaughn | Resort Anthem |
| [Your Body](https://textage.cc/score/9/yourbody.html) | good-cool feat. Andrea L.Hopkins | 9th style |
| [ËVOLUTIΦN](https://textage.cc/score/19/evlution.html) | TЁЯRA | Lincle |
| [あいつら全員同窓会](https://textage.cc/score/29/_aitsura.html) | ずっと真夜中でいいのに。 | CastHour |
| [いつかオトナになれるといいね。](https://textage.cc/score/30/_itsuoto.html) | ツユ | RESIDENT |
| [お命ちょうDAI！901娘](https://textage.cc/score/24/_oinochi.html) | DJ SHARPNEL feat. みらい | SINOBUZ |
| [ぐだふわエブリデー](https://textage.cc/score/29/_gudafwa.html) | Remixed by Xceon feat. Marcia(幽閉サテライト) | CastHour |
| [ちゅ、多様性。](https://textage.cc/score/31/_chutayo.html) | ano | EPOLIS |
| [ちょっときいてな (ZANSHIN-NA MIX)](https://textage.cc/score/s/_chotto.html) | Laugh & Peace | substream |
| [どんなときも。](https://textage.cc/score/10/_donna.html) | Mr.T と Brother Hiro | 10th style |
| [アタックNO.3](https://textage.cc/score/16/_atk_no3.html) | IDEA NOTE | EMPRESS |
| [カミロ・ウナ・メンデス](https://textage.cc/score/14/_camiro.html) | 山根ミチル | GOLD |
| [ガヴリールドロップキック](https://textage.cc/score/27/_gabriel.html) | Remixed by かめりあ | HEROIC VERSE |
| [キャッシュレスは愛情消すティッシュ](https://textage.cc/score/12/_tissue.html) | GINGER | HAPPY SKY |
| [サクラあっぱれーしょん](https://textage.cc/score/26/_sappare.html) | Remixed by BEMANI Sound Team "TAG" feat. 柊木りお | Rootage |
| [シティ・エンジェル](https://textage.cc/score/14/_ctangel.html) | PINK PONG | GOLD |
| [デモーニッシュ](https://textage.cc/score/29/_damonis.html) | ツユ | CastHour |
| [デンドロビウム](https://textage.cc/score/22/_dendrob.html) | TAG | PENDUAL |
| [フェイクアウト](https://textage.cc/score/22/_fakeout.html) | Last Note. feat.mirin | PENDUAL |
| [フェティッシュペイパー ～脇の汗回転ガール～](https://textage.cc/score/17/_fetish.html) | ガキ大将ティーム | SIRIUS |
| [マインド・ゲーム](https://textage.cc/score/21/_mind_gm.html) | 96 with メカショッチョー | SPADA |
| [マツケンサンバII](https://textage.cc/score/30/_matuken.html) | Remixed by Ryu☆ feat. BEMANI Sound Team "ショッチョー" & イオシスコーラス隊 | RESIDENT |
| [ラクエン Feat.Chiharu Chonan -JAKA respect for K.S.K. Remix](https://textage.cc/score/18/_rakuenr.html) | Remixed by JAKAZiD | Resort Anthem |
| [一途な恋 (HYPER J-EURO MIX)](https://textage.cc/score/10/_ichizu.html) | TЁЯRA | 10th style |
| [令和 (1991RAVE REMIX)](https://textage.cc/score/27/_reiwa_r.html) | ゴールデンボンバー | HEROIC VERSE |
| [俺ら東京さ行ぐだ](https://textage.cc/score/27/_oratoky.html) | Remixed by すわひでお & uno(IOSYS) | HEROIC VERSE |
| [傷つけど、愛してる。](https://textage.cc/score/31/_kizutkd.html) | ツユ | EPOLIS |
| [全力 SPECIAL VACATION!! ～限りある休日～](https://textage.cc/score/22/_fullpwr.html) | DJ GW | PENDUAL |
| [叶うまでは](https://textage.cc/score/15/_kanau.html) | ウッチーズ | DJ TROOPERS |
| [合体せよ!ストロングイェーガー!!](https://textage.cc/score/8/_tstrong.html) | L.E.D. | 8th style |
| [夜のサングラス](https://textage.cc/score/8/_yorusun.html) | School(good-cool feat. すわひでお) | 8th style |
| [天国のキッス ～D.J.TAKA'S STYLE～](https://textage.cc/score/5/_tenkiss.html) | オセロ | 5th style |
| [太陽SUNSUNボンジュールアバンチュール](https://textage.cc/score/23/_taiysun.html) | Project B- | copula |
| [幻想系世界修復少女](https://textage.cc/score/21/_gensouk.html) | Last Note. | SPADA |
| [御千手メディテーション](https://textage.cc/score/21/_osenju.html) | 昇天家族 | SPADA |
| [恋愛レボリューション21 -秋葉工房mix-](https://textage.cc/score/18/_love21.html) | DJ Command feat. うさ＆ともみん | Resort Anthem |
| [惑 -perplexity-](https://textage.cc/score/11/_perplex.html) | Osamu Kubota | IIDX RED |
| [新時代](https://textage.cc/score/30/_s_jidai.html) | Remixed by Nhato feat. 花たん | RESIDENT |
| [昭和企業戦士荒山課長](https://textage.cc/score/9/_showa.html) | AKIRA YAMAOKA | 9th style |
| [晴天Bon Voyage](https://textage.cc/score/20/_seiten.html) | TOMOSUKE × seiya-murai feat. ALT | tricoro |
| [死神自爆中二妹アイドルももかりん(1歳)](https://textage.cc/score/21/_momoka.html) | 山本椛 | SPADA |
| [湘南族 -cannibal coast-](https://textage.cc/score/15/_shonan.html) | Aural Vampire | DJ TROOPERS |
| [炸裂！イェーガー電光チョップ!! (JAEGER FINAL ATTACK)](https://textage.cc/score/23/_jfinala.html) | L.E.D. | copula |
| [生きるよすが](https://textage.cc/score/30/_ikiruyo.html) | 月詠み | RESIDENT |
| [紅蓮華](https://textage.cc/score/28/_gurenge.html) | Covered by BEMANI Sound Team "HuΣeR" feat. Mayumi Morinaga | BISTROVER |
| [虹色の花](https://textage.cc/score/20/_njihana.html) | Akhuta y OJ | tricoro |
| [踊](https://textage.cc/score/29/_odo.html) | Ado | CastHour |
| [踊る！福神漬 (CALCUTTA)](https://textage.cc/score/2/_calcuta.html) | DR.BOMBAY | 2nd style |
| [野球の遊び方 そしてその歴史 ～決定版～](https://textage.cc/score/21/_howbase.html) | あさき大監督 | SPADA |
| [電人イェーガーのテーマ (Theme of DENJIN J)](https://textage.cc/score/6/_theme_j.html) | L.E.D. | 6th style |
| [鬼言集](https://textage.cc/score/14/_kgonshu.html) | あさき | GOLD |

### 家用版

| Textage 曲名 | 曲师 | 版本 |
| --- | --- | --- |
| [321 STARS](https://textage.cc/score/0/321stars.html) | DJ SIMON | Consumer only |
| [5PM ETERNAL](https://textage.cc/score/0/5eternal.html) | GUHROOVY fw. NO+CHIN | Consumer only |
| [80's CAPSULE](https://textage.cc/score/0/80s_caps.html) | め組upper-slope | Consumer only |
| [Attack the music](https://textage.cc/score/0/atkmusic.html) | DJ FX | Consumer only |
| [Bad boy](https://textage.cc/score/2/badboy3.html) | Vivi | 2nd style |
| [Bad boy](https://textage.cc/score/2/badboy.html) | Vivi | 2nd style |
| [Beginning of life](https://textage.cc/score/1/begining.html) | QUADRA | 1st style |
| [Beginning of life (THE GROUND PULSE MIX)](https://textage.cc/score/0/begin_cr.html) | QUADRA / Remixed by QUADRA | Consumer only |
| [Biometrics Warrior](https://textage.cc/score/0/biometri.html) | GUHROOVY fw. NO+CHIN | Consumer only |
| [Bleeding Luv ～Immorality act～](https://textage.cc/score/0/bleedluv.html) | Xephia (Tatsh+Yuta) | Consumer only |
| [breathless](https://textage.cc/score/0/breathls.html) | Studio Bongo Mango feat.Tomoko Kataoka | Consumer only |
| [BRING HER DOWN](https://textage.cc/score/7/bringher.html) | AKIRA YAMAOKA | 7th style |
| [c-r-a-c-k-ER](https://textage.cc/score/0/cracker.html) | GWASHI | Consumer only |
| [CALDERA](https://textage.cc/score/0/caldera.html) | CALF | Consumer only |
| [celebrate](https://textage.cc/score/1/celeb.html) | JJ COMPANY | 1st style |
| [Celebration](https://textage.cc/score/0/clbrtion.html) | WaveGroup/DJ TK-ST | Consumer only |
| [Changes](https://textage.cc/score/0/change_r.html) | RYOTA MITSUNAGA | Consumer only |
| [CRYMSON](https://textage.cc/score/0/crymson.html) | RAM | Consumer only |
| [DENGUE](https://textage.cc/score/0/dengue.html) | Macky | Consumer only |
| [dissolve](https://textage.cc/score/8/dissolve.html) | kobo | 8th style |
| [dissolve](https://textage.cc/score/8/disolv16.html) | kobo | 8th style |
| [diving money](https://textage.cc/score/1/dvmoney.html) | QUADRA | 1st style |
| [DUNE](https://textage.cc/score/0/dune.html) | napakick feat. Taja | Consumer only |
| [e-motion](https://textage.cc/score/1/emo1stus.html) | e.o.s. | 1st style |
| [Electrified](https://textage.cc/score/0/elecfied.html) | SySF. | Consumer only |
| [Electrorgasm](https://textage.cc/score/0/elecgasm.html) | Sota Fujimori | Consumer only |
| [Endless Summer Story](https://textage.cc/score/0/endless.html) | DJ Yoshitaka feat.星野奏子 | Consumer only |
| [ERaSeR EnGinE DistorteD](https://textage.cc/score/0/eraserdd.html) | L.E.D.-G VS GUHROOVY | Consumer only |
| [ErAseRmoToR maXimUM](https://textage.cc/score/0/eraser.html) | L.E.D.-G VS GUHROOVY | Consumer only |
| [feeling of love](https://textage.cc/score/0/feelinl5.html) | youhei shimizu | Consumer only |
| [First Day](https://textage.cc/score/0/firstday.html) | Timo Maas | Consumer only |
| [FLAG OF PEACE](https://textage.cc/score/0/flag_pce.html) | GUHROOVY fw. NO+CHIN | Consumer only |
| [Funkytown](https://textage.cc/score/0/funktown.html) | Lipps Inc. | Consumer only |
| [g.m.d.](https://textage.cc/score/1/gmd_us.html) | DJ mazinger featuring Muhammad | 1st style |
| [g.m.d.](https://textage.cc/score/1/gmd.html) | DJ mazinger featuring Muhammad | 1st style |
| [g.m.d.](https://textage.cc/score/1/gmd3a.html) | DJ mazinger featuring Muhammad | 1st style |
| [General Relativity](https://textage.cc/score/7/generald.html) | SYMPHONIC DEFOGGERS | 7th style |
| [General Relativity](https://textage.cc/score/7/general.html) | SYMPHONIC DEFOGGERS | 7th style |
| [Go Berzerk](https://textage.cc/score/0/go_brzk.html) | Scott Brown | Consumer only |
| [Guilt & Love](https://textage.cc/score/0/guilt_lv.html) | The Plastic Ambition(jun & DJ YOSHITAKA) | Consumer only |
| [Gymnopedie 009](https://textage.cc/score/0/gymno009.html) | Studio Bongo Mango feat.Junko Wada(BE THE VOICE) | Consumer only |
| [Hybrid Landscape](https://textage.cc/score/0/hybrid_l.html) | Sota Fujimori | Consumer only |
| [IceCube Pf. (RX-Ver.S.P.L.)](https://textage.cc/score/0/icecube.html) | 高田雅史 | Consumer only |
| [INFINITE PRAYER -floating flock style-](https://textage.cc/score/0/inf_ffs.html) | L.E.D.feat.GORO | Consumer only |
| [jelly kiss](https://textage.cc/score/8/jellyemp.html) | Togo project feat. Sana | 8th style |
| [jelly kiss](https://textage.cc/score/8/jelly.html) | Togo project feat. Sana | 8th style |
| [jelly kiss -Midihead's Smack Mix-](https://textage.cc/score/0/jelly_r.html) | Togo project feat.Sana(Remixed by Midihead) | Consumer only |
| [Lift Me Up](https://textage.cc/score/0/liftmeup.html) | Moby | Consumer only |
| [LIGHT MOTION](https://textage.cc/score/0/ltmotion.html) | RAM | Consumer only |
| [LOVE BOX](https://textage.cc/score/0/lovebox.html) | め組upper-slope | Consumer only |
| [LUV TO ME (disco mix)](https://textage.cc/score/1/luvdis3a.html) | tigerYAMATO | 1st style |
| [LUV TO ME (disco mix)](https://textage.cc/score/1/luvdisco.html) | tigerYAMATO | 1st style |
| [Melt in my arms](https://textage.cc/score/1/melt_cs.html) | Honey P feat. Asuka.M | 1st style |
| [OUTER LIMITS](https://textage.cc/score/8/outlmtdd.html) | L.E.D.-G | 8th style |
| [OUTER LIMITS](https://textage.cc/score/8/outlmts.html) | L.E.D.-G | 8th style |
| [paramnesia](https://textage.cc/score/0/prmnesia.html) | Shinji Ushiroda | Consumer only |
| [patsenner](https://textage.cc/score/1/patsen.html) | dj nagureo | 1st style |
| [perfect free](https://textage.cc/score/1/perfect.html) | nite system | 1st style |
| [Pluto](https://textage.cc/score/0/pluto.html) | Black∞Hole | Consumer only |
| [PRAT FALL](https://textage.cc/score/0/pratfall.html) | SPON | Consumer only |
| [SANA MOLLETTE NE ENTE (B.L.T.STYLE)](https://textage.cc/score/0/sana_blt.html) | Togo Project feat. Sana | Consumer only |
| [Sense](https://textage.cc/score/3/sense3a.html) | good-cool | 3rd style |
| [soldier's waltz](https://textage.cc/score/15/solwaltz.html) | DAJI | DJ TROOPERS |
| [Special energy](https://textage.cc/score/1/spenergy.html) | DJ FX | 1st style |
| [STEP INTO THE NEW WORLD](https://textage.cc/score/0/stepinto.html) | L.E.D.-G VS GUHROOVY fw NO+CHIN | Consumer only |
| [Strong Woman feat.DABO](https://textage.cc/score/0/strwoman.html) | Asami | Consumer only |
| [suggestion](https://textage.cc/score/0/suggest.html) | kita-g | Consumer only |
| [Sunshine Hero](https://textage.cc/score/0/sunshero.html) | kors k feat.Mari*Co | Consumer only |
| [super highway](https://textage.cc/score/0/shighway.html) | nouvo nude | Consumer only |
| [symptom](https://textage.cc/score/0/symptom.html) | kobo vs kr:ague | Consumer only |
| [The Way You Move](https://textage.cc/score/0/theway_u.html) | Paul Grogan Featuring Natalie Martin | Consumer only |
| [Toxic](https://textage.cc/score/0/toxic.html) | WaveGroup/Shoichiro Hirata | Consumer only |
| [Trancemission](https://textage.cc/score/0/tmission.html) | napakick | Consumer only |
| [Treasure×Star](https://textage.cc/score/0/treastar.html) | NAOKI & Ryu☆ fw.さちまゆ | Consumer only |
| [Troposphere](https://textage.cc/score/0/troposph.html) | kobo | Consumer only |
| [Turning the motor over](https://textage.cc/score/0/turning.html) | Delaware feat. Jeff Coote | Consumer only |
| [VANISHING POINT](https://textage.cc/score/0/vanishpt.html) | DJ CHUCKY | Consumer only |
| [Virtual Insanity](https://textage.cc/score/0/vinsanty.html) | WaveGroup/DJ TK-ST | Consumer only |
| [WHAT'S NEXT?](https://textage.cc/score/0/whatnext.html) | SLAKE feat. DAINA NORMAN | Consumer only |
| [You Really Got Me](https://textage.cc/score/0/yougotme.html) | WaveGroup/Shoichiro Hirata | Consumer only |
| [エブリデイ・ラブリデイ -L.E.D.STYLE MIX-](https://textage.cc/score/0/_evryday.html) | Togo-chef feat.Sana | Consumer only |
| [炸裂！イェーガー電光チョップ!!](https://textage.cc/score/23/_j_final.html) | L.E.D. | copula |
| [風の谷のDREAM](https://textage.cc/score/0/_kazedrm.html) | PINK PONG | Consumer only |

### 状态未知

| Textage 曲名 | 曲师 | 版本 |
| --- | --- | --- |
| [Beginning of life](https://textage.cc/score/1/beginin5.html) | QUADRA | 1st style |
