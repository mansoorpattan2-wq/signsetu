import { useEffect, useMemo, useState } from 'react';
import {
  Award,
  BookOpen,
  Camera,
  CheckCircle2,
  Compass,
  Dumbbell,
  FileText,
  Flame,
  Home,
  Languages,
  Settings,
  Sparkles,
} from 'lucide-react';
import { CameraPracticeModal } from './components/CameraPracticeModal';
import { PracticeQuizView } from './components/PracticeQuizView';
import { SignDetailModal } from './components/SignDetailModal';
import { ToolsViews } from './components/ToolsViews';
import {
  ALL_SIGNS,
  CATEGORY_LABELS,
  LANGUAGES,
  REAL_LIFE_SCENARIOS,
  computeBadges,
  getOrderedLessons,
  getSignOfTheDay,
  getSignsForLanguage,
} from './data/signData';
import type {
  LearningGoal,
  Locale,
  MainTab,
  SignItem,
  SignLanguageCode,
  ThemeMode,
  ToolsSubTab,
  UserProgress,
} from './types';

const STORAGE_KEY = 'signsetu_web_progress_v1';

const DEFAULT_PROGRESS: UserProgress = {
  xp: 0,
  streakDays: 1,
  practicedIds: [],
  masteredIds: [],
  emergencyPracticed: false,
};

function loadProgress(): UserProgress {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return DEFAULT_PROGRESS;
    return { ...DEFAULT_PROGRESS, ...JSON.parse(raw) };
  } catch {
    return DEFAULT_PROGRESS;
  }
}

export function App() {
  const [tab, setTab] = useState<MainTab>('home');
  const [toolsTab, setToolsTab] = useState<ToolsSubTab>('compare');
  const [language, setLanguage] = useState<SignLanguageCode>('ISL');
  const [locale, setLocale] = useState<Locale>('en');
  const [theme, setTheme] = useState<ThemeMode>('cream');
  const [fontScale, setFontScale] = useState<number>(1);
  const [goal, setGoal] = useState<LearningGoal>('general');
  const [progress, setProgress] = useState<UserProgress>(loadProgress);

  const [selectedSign, setSelectedSign] = useState<SignItem | null>(null);
  const [cameraSign, setCameraSign] = useState<SignItem | null>(null);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(progress));
    } catch {
      // ignore storage quota errors
    }
  }, [progress]);

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme);
    document.documentElement.style.fontSize = `${16 * fontScale}px`;
  }, [theme, fontScale]);

  const langMeta = LANGUAGES[language];
  const langSigns = useMemo(() => getSignsForLanguage(language), [language]);
  const lessons = useMemo(
    () => getOrderedLessons(language, goal),
    [language, goal]
  );
  const signOfDay = useMemo(() => getSignOfTheDay(language), [language]);

  const badges = useMemo(
    () =>
      computeBadges(
        progress.xp,
        progress.streakDays,
        progress.masteredIds.length,
        progress.emergencyPracticed
      ),
    [progress]
  );

  const awardPractice = (sign: SignItem, xpAmount = 25) => {
    setProgress((prev) => {
      const practicedIds = prev.practicedIds.includes(sign.id)
        ? prev.practicedIds
        : [...prev.practicedIds, sign.id];
      return {
        ...prev,
        xp: prev.xp + (prev.practicedIds.includes(sign.id) ? 10 : xpAmount),
        practicedIds,
        emergencyPracticed:
          prev.emergencyPracticed || sign.category === 'EMERGENCY',
      };
    });
  };

  const awardMastery = (sign: SignItem) => {
    setProgress((prev) => {
      const already = prev.masteredIds.includes(sign.id);
      const practicedIds = prev.practicedIds.includes(sign.id)
        ? prev.practicedIds
        : [...prev.practicedIds, sign.id];
      const masteredIds = already
        ? prev.masteredIds
        : [...prev.masteredIds, sign.id];
      return {
        ...prev,
        xp: prev.xp + (already ? 0 : 50),
        practicedIds,
        masteredIds,
        emergencyPracticed:
          prev.emergencyPracticed || sign.category === 'EMERGENCY',
      };
    });
  };

  const masteredInLang = langSigns.filter((s) =>
    progress.masteredIds.includes(s.id)
  ).length;
  const masteryPct = Math.round(
    (masteredInLang / Math.max(1, langSigns.length)) * 100
  );

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-inner">
          <div className="brand-group">
            <img
              src="/signsetu_mark.png"
              alt="SignSetu logo"
              className="brand-mark"
            />
            <div>
              <h1 className="brand-title">SignSetu</h1>
              <p className="brand-sub">
                {locale === 'hi'
                  ? 'आपके हाथों की अपनी आवाज़ है'
                  : 'Your hands have a voice · ISL · ASL · BSL'}
              </p>
            </div>
          </div>

          <nav className="nav-pills" aria-label="Main navigation">
            <button
              className={`nav-pill ${tab === 'home' ? 'active' : ''}`}
              onClick={() => setTab('home')}
            >
              <Home size={16} /> {locale === 'hi' ? 'होम' : 'Home'}
            </button>
            <button
              className={`nav-pill ${tab === 'lessons' ? 'active' : ''}`}
              onClick={() => setTab('lessons')}
            >
              <BookOpen size={16} /> {locale === 'hi' ? 'पाठ' : 'Lessons'}
            </button>
            <button
              className={`nav-pill ${tab === 'practice' ? 'active' : ''}`}
              onClick={() => setTab('practice')}
            >
              <Dumbbell size={16} /> {locale === 'hi' ? 'अभ्यास' : 'Practice'}
            </button>
            <button
              className={`nav-pill ${tab === 'tools' ? 'active' : ''}`}
              onClick={() => setTab('tools')}
            >
              <Compass size={16} /> {locale === 'hi' ? 'टूल' : 'Tools'}
            </button>
            <button
              className={`nav-pill ${tab === 'settings' ? 'active' : ''}`}
              onClick={() => setTab('settings')}
            >
              <Settings size={16} /> {locale === 'hi' ? 'सेटिंग्स' : 'Settings'}
            </button>
          </nav>

          <div className="controls-row">
            <div className="lang-chip-group" aria-label="Sign language pack">
              {(['ISL', 'ASL', 'BSL'] as SignLanguageCode[]).map((code) => (
                <button
                  key={code}
                  className={`lang-chip ${language === code ? 'active' : ''}`}
                  style={
                    language === code
                      ? { background: LANGUAGES[code].accentHex }
                      : undefined
                  }
                  onClick={() => setLanguage(code)}
                >
                  {code}
                </button>
              ))}
            </div>
            <button
              className="btn btn-sm"
              onClick={() => setLocale((l) => (l === 'en' ? 'hi' : 'en'))}
              title="Switch UI language"
            >
              <Languages size={14} /> {locale === 'en' ? 'हिन्दी' : 'EN'}
            </button>
          </div>
        </div>
      </header>

      <main className="main-container">
        {tab === 'home' && (
          <div style={{ display: 'grid', gap: 20 }}>
            <section className="hero-card">
              <div>
                <span
                  className="badge-pill"
                  style={{
                    background: 'rgba(255,255,255,0.16)',
                    color: '#ffffff',
                    marginBottom: 10,
                  }}
                >
                  {language} · {langMeta.fullName}
                </span>
                <h2 style={{ margin: '0 0 8px', fontSize: '1.8rem' }}>
                  {locale === 'hi'
                    ? `${langMeta.hindiName} सीखें`
                    : `Learn ${langMeta.fullName}`}
                </h2>
                <p style={{ margin: '0 0 16px', opacity: 0.92, lineHeight: 1.5 }}>
                  {langMeta.shortSummary}
                </p>
                <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
                  <button
                    className="btn btn-teal"
                    onClick={() => setTab('lessons')}
                  >
                    <BookOpen size={16} /> Start Learning
                  </button>
                  <button
                    className="btn"
                    style={{
                      background: 'rgba(255,255,255,0.14)',
                      color: '#fff',
                      borderColor: 'rgba(255,255,255,0.35)',
                    }}
                    onClick={() => setCameraSign(signOfDay)}
                  >
                    <Camera size={16} /> Camera Mirror
                  </button>
                </div>
              </div>

              <div
                style={{
                  background: 'rgba(255,255,255,0.12)',
                  borderRadius: 16,
                  padding: 18,
                  border: '1px solid rgba(255,255,255,0.2)',
                }}
              >
                <div style={{ fontSize: '0.8rem', opacity: 0.85, marginBottom: 4 }}>
                  Sign of the Day ({language})
                </div>
                <div style={{ fontSize: '1.3rem', fontWeight: 700, marginBottom: 6 }}>
                  {signOfDay.word} ({signOfDay.wordHindi})
                </div>
                <p style={{ margin: '0 0 12px', fontSize: '0.88rem', opacity: 0.92 }}>
                  {locale === 'hi' ? signOfDay.explanationHindi : signOfDay.explanation}
                </p>
                <button
                  className="btn btn-sm"
                  style={{ background: '#fff', color: '#1b1b2f', border: 'none' }}
                  onClick={() => setSelectedSign(signOfDay)}
                >
                  View 5-Part Breakdown
                </button>
              </div>
            </section>

            <section className="stats-grid">
              <div className="card">
                <div className="muted" style={{ fontSize: '0.82rem' }}>Total XP</div>
                <div style={{ fontSize: '1.6rem', fontWeight: 700, display: 'flex', alignItems: 'center', gap: 6 }}>
                  <Sparkles size={20} color="var(--saffron)" /> {progress.xp}
                </div>
              </div>
              <div className="card">
                <div className="muted" style={{ fontSize: '0.82rem' }}>Active Streak</div>
                <div style={{ fontSize: '1.6rem', fontWeight: 700, display: 'flex', alignItems: 'center', gap: 6 }}>
                  <Flame size={20} color="var(--red)" /> {progress.streakDays}d
                </div>
              </div>
              <div className="card">
                <div className="muted" style={{ fontSize: '0.82rem' }}>{language} Mastery</div>
                <div style={{ fontSize: '1.6rem', fontWeight: 700, marginBottom: 6 }}>
                  {masteredInLang}/{langSigns.length}
                </div>
                <div className="progress-track">
                  <div className="progress-fill" style={{ width: `${masteryPct}%` }} />
                </div>
              </div>
              <div className="card">
                <div className="muted" style={{ fontSize: '0.82rem' }}>Learning Goal</div>
                <select
                  className="input-field"
                  style={{ marginTop: 6, padding: '6px 10px' }}
                  value={goal}
                  onChange={(e) => setGoal(e.target.value as LearningGoal)}
                >
                  <option value="general">Balanced Path</option>
                  <option value="family">Family &amp; Greetings</option>
                  <option value="school">School &amp; Alphabet</option>
                  <option value="emergency">Emergency First</option>
                </select>
              </div>
            </section>

            <section className="card">
              <h3 style={{ margin: '0 0 12px' }}>
                <Award size={18} style={{ verticalAlign: 'middle', marginRight: 6 }} />
                Achievement Badges
              </h3>
              <div className="stats-grid">
                {badges.map((b) => (
                  <div
                    key={b.id}
                    className="card-subtle"
                    style={{ opacity: b.unlocked ? 1 : 0.52 }}
                  >
                    <div style={{ fontWeight: 700, marginBottom: 4 }}>
                      {b.unlocked ? '★ ' : '○ '}
                      {b.title}
                    </div>
                    <div className="muted" style={{ fontSize: '0.8rem' }}>
                      {b.description}
                    </div>
                  </div>
                ))}
              </div>
            </section>

            <section className="card">
              <h3 style={{ margin: '0 0 12px' }}>Real-Life Roleplay Scenarios</h3>
              <div className="grid-2">
                {REAL_LIFE_SCENARIOS.map((sc) => (
                  <div key={sc.id} className="card-subtle">
                    <h4 style={{ margin: '0 0 4px' }}>
                      {locale === 'hi' ? sc.titleHi : sc.titleEn}
                    </h4>
                    <p className="muted" style={{ margin: '0 0 10px', fontSize: '0.84rem' }}>
                      {sc.setting}
                    </p>
                    <div style={{ display: 'grid', gap: 8 }}>
                      {sc.steps.map((step) => {
                        const match = ALL_SIGNS.find(
                          (s) =>
                            s.language === language &&
                            s.compareKey === step.compareKey
                        );
                        return (
                          <div
                            key={step.id}
                            style={{
                              display: 'flex',
                              justifyContent: 'space-between',
                              alignItems: 'center',
                              gap: 8,
                            }}
                          >
                            <span style={{ fontSize: '0.86rem' }}>
                              <strong>{step.speaker}:</strong>{' '}
                              {locale === 'hi' ? step.promptHi : step.promptEn}
                            </span>
                            {match && (
                              <button
                                className="btn btn-sm"
                                onClick={() => setSelectedSign(match)}
                              >
                                {match.word}
                              </button>
                            )}
                          </div>
                        );
                      })}
                    </div>
                  </div>
                ))}
              </div>
            </section>
          </div>
        )}

        {tab === 'lessons' && (
          <div style={{ display: 'grid', gap: 16 }}>
            <div className="card">
              <h2 style={{ margin: '0 0 4px' }}>
                {language} Learning Roadmap
              </h2>
              <p className="muted" style={{ margin: 0 }}>
                Tap any sign to inspect its 5 parameters, motion steps, regional variations, and practice in the Camera Mirror.
              </p>
            </div>
            {lessons.map((mod) => {
              const cat = CATEGORY_LABELS[mod.category];
              const modSigns = mod.signIds
                .map((id) => ALL_SIGNS.find((s) => s.id === id))
                .filter((s): s is SignItem => Boolean(s));
              return (
                <div key={mod.id} className="card">
                  <div
                    style={{
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                      gap: 10,
                      marginBottom: 12,
                      flexWrap: 'wrap',
                    }}
                  >
                    <div>
                      <span
                        className="badge-pill"
                        style={{ background: langMeta.accentBg, marginBottom: 6 }}
                      >
                        Module {mod.order} · {locale === 'hi' ? cat.hi : cat.en}
                      </span>
                      <h3 style={{ margin: 0 }}>
                        {locale === 'hi' ? mod.descriptionHi : mod.descriptionEn}
                      </h3>
                    </div>
                  </div>
                  <div className="grid-3">
                    {modSigns.map((sign) => {
                      const mastered = progress.masteredIds.includes(sign.id);
                      return (
                        <div key={sign.id} className="card-subtle">
                          <div
                            style={{
                              display: 'flex',
                              justifyContent: 'space-between',
                              alignItems: 'center',
                              marginBottom: 6,
                            }}
                          >
                            <strong>{sign.word}</strong>
                            {mastered && (
                              <CheckCircle2 size={16} color="var(--teal-text)" />
                            )}
                          </div>
                          <div className="muted" style={{ fontSize: '0.82rem', marginBottom: 8 }}>
                            {sign.wordHindi} · {sign.difficulty} ·{' '}
                            {sign.twoHanded ? '2-Hand' : '1-Hand'}
                          </div>
                          <div style={{ display: 'flex', gap: 8 }}>
                            <button
                              className="btn btn-sm btn-primary"
                              onClick={() => setSelectedSign(sign)}
                            >
                              Learn
                            </button>
                            <button
                              className="btn btn-sm"
                              onClick={() => setCameraSign(sign)}
                            >
                              <Camera size={14} /> Mirror
                            </button>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </div>
              );
            })}
          </div>
        )}

        {tab === 'practice' && (
          <PracticeQuizView
            language={language}
            locale={locale}
            onSelectSign={setSelectedSign}
            onOpenCamera={setCameraSign}
            onAwardXp={(sign, xp) => awardPractice(sign, xp)}
          />
        )}

        {tab === 'tools' && (
          <ToolsViews
            language={language}
            locale={locale}
            activeSubTab={toolsTab}
            onChangeSubTab={setToolsTab}
            onSelectSign={setSelectedSign}
            onOpenCamera={setCameraSign}
          />
        )}

        {tab === 'settings' && (
          <div className="grid-2">
            <div className="card">
              <h2 style={{ margin: '0 0 14px' }}>Accessibility &amp; Appearance</h2>
              <div style={{ display: 'grid', gap: 14 }}>
                <div>
                  <label style={{ display: 'block', fontWeight: 600, marginBottom: 6 }}>
                    Color Theme
                  </label>
                  <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                    {(
                      [
                        ['cream', 'Warm Cream'],
                        ['night', 'Night Indigo'],
                        ['high-contrast', 'High Contrast'],
                      ] as const
                    ).map(([mode, label]) => (
                      <button
                        key={mode}
                        className={`btn btn-sm ${theme === mode ? 'btn-primary' : ''}`}
                        onClick={() => setTheme(mode)}
                      >
                        {label}
                      </button>
                    ))}
                  </div>
                </div>

                <div>
                  <label style={{ display: 'block', fontWeight: 600, marginBottom: 6 }}>
                    Text Size ({Math.round(fontScale * 100)}%)
                  </label>
                  <input
                    type="range"
                    min={0.9}
                    max={1.25}
                    step={0.05}
                    value={fontScale}
                    onChange={(e) => setFontScale(Number(e.target.value))}
                  />
                </div>

                <div>
                  <button
                    className="btn btn-danger btn-sm"
                    onClick={() => setProgress(DEFAULT_PROGRESS)}
                  >
                    Reset Local Learning Progress
                  </button>
                </div>
              </div>
            </div>

            <div className="card">
              <h2 style={{ margin: '0 0 10px' }}>About SignSetu</h2>
              <p className="muted" style={{ margin: '0 0 14px', lineHeight: 1.55 }}>
                SignSetu is a bilingual (English &amp; हिन्दी) ISL, ASL, and BSL sign-language training platform built with a privacy-first camera mirror and independent language packs.
              </p>
              <a
                href="/docs/SignSetu_Product_and_Security_Specification.pdf"
                target="_blank"
                rel="noreferrer"
                className="btn btn-primary"
                style={{ textDecoration: 'none' }}
              >
                <FileText size={16} /> View Product &amp; Security Spec (PDF)
              </a>
            </div>
          </div>
        )}
      </main>

      <footer className="footer-note">
        SignSetu Web · ISL · ASL · BSL · Educational reference powered by ISLRTC, ASL &amp; BSL public resources
      </footer>

      <SignDetailModal
        sign={selectedSign}
        locale={locale}
        isPracticed={
          selectedSign ? progress.practicedIds.includes(selectedSign.id) : false
        }
        isMastered={
          selectedSign ? progress.masteredIds.includes(selectedSign.id) : false
        }
        onClose={() => setSelectedSign(null)}
        onPractice={(s) => awardPractice(s, 25)}
        onMaster={(s) => awardMastery(s)}
        onOpenCamera={(s) => {
          setSelectedSign(null);
          setCameraSign(s);
        }}
      />

      <CameraPracticeModal
        sign={cameraSign}
        locale={locale}
        onClose={() => setCameraSign(null)}
        onCompletePractice={(s) => awardPractice(s, 25)}
      />
    </div>
  );
}

export default App;
