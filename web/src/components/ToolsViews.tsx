import { useMemo, useState } from 'react';
import {
  AlertTriangle,
  BookOpen,
  Camera,
  GitCompare,
  MessageSquarePlus,
  Search,
  Trash2,
} from 'lucide-react';
import {
  ALL_SIGNS,
  CATEGORY_LABELS,
  EMERGENCY_PHRASES,
  LEARN_GUIDES,
  getCompareEntries,
  getSignsForLanguage,
} from '../data/signData';
import type {
  Locale,
  SignItem,
  SignLanguageCode,
  ToolsSubTab,
} from '../types';

interface Props {
  language: SignLanguageCode;
  locale: Locale;
  activeSubTab: ToolsSubTab;
  onChangeSubTab: (tab: ToolsSubTab) => void;
  onSelectSign: (sign: SignItem) => void;
  onOpenCamera: (sign: SignItem) => void;
}

export function ToolsViews({
  language,
  locale,
  activeSubTab,
  onChangeSubTab,
  onSelectSign,
  onOpenCamera,
}: Props) {
  const [query, setQuery] = useState('');
  const [langFilter, setLangFilter] = useState<SignLanguageCode | 'ALL'>('ALL');
  const [sentenceTokens, setSentenceTokens] = useState<SignItem[]>([]);

  const compareEntries = useMemo(() => getCompareEntries(), []);
  const langSigns = useMemo(() => getSignsForLanguage(language), [language]);
  const guides = LEARN_GUIDES[language];
  const emergencyList = EMERGENCY_PHRASES[language];

  const dictionaryResults = useMemo(() => {
    const q = query.trim().toLowerCase();
    return ALL_SIGNS.filter((s) => {
      if (langFilter !== 'ALL' && s.language !== langFilter) return false;
      if (!q) return true;
      return (
        s.word.toLowerCase().includes(q) ||
        s.wordHindi.toLowerCase().includes(q) ||
        s.category.toLowerCase().includes(q) ||
        s.handshape.toLowerCase().includes(q)
      );
    });
  }, [query, langFilter]);

  const sentencePreview = useMemo(() => {
    if (sentenceTokens.length === 0) return null;
    const words = sentenceTokens.map((t) => t.word.replace('Letter ', ''));
    const wordsHi = sentenceTokens.map((t) => t.wordHindi);
    return {
      gloss: words.map((w) => w.toUpperCase()).join(' · '),
      english: words.join(' '),
      hindi: wordsHi.join(' '),
    };
  }, [sentenceTokens]);

  return (
    <div>
      <div className="subtab-bar">
        <button
          className={`nav-pill ${activeSubTab === 'compare' ? 'active' : ''}`}
          onClick={() => onChangeSubTab('compare')}
        >
          <GitCompare size={15} /> Compare ISL·ASL·BSL
        </button>
        <button
          className={`nav-pill ${activeSubTab === 'dictionary' ? 'active' : ''}`}
          onClick={() => onChangeSubTab('dictionary')}
        >
          <Search size={15} /> Dictionary
        </button>
        <button
          className={`nav-pill ${activeSubTab === 'sentence' ? 'active' : ''}`}
          onClick={() => onChangeSubTab('sentence')}
        >
          <MessageSquarePlus size={15} /> Sentence Builder
        </button>
        <button
          className={`nav-pill ${activeSubTab === 'guides' ? 'active' : ''}`}
          onClick={() => onChangeSubTab('guides')}
        >
          <BookOpen size={15} /> Learn Guides
        </button>
        <button
          className={`nav-pill ${activeSubTab === 'emergency' ? 'active' : ''}`}
          onClick={() => onChangeSubTab('emergency')}
        >
          <AlertTriangle size={15} /> Emergency Pack
        </button>
      </div>

      {activeSubTab === 'compare' && (
        <div style={{ display: 'grid', gap: 14 }}>
          <div className="card">
            <h2 style={{ margin: '0 0 6px' }}>
              {locale === 'hi'
                ? 'ISL · ASL · BSL तुलना'
                : 'Side-by-Side Comparison: ISL · ASL · BSL'}
            </h2>
            <p className="muted" style={{ margin: 0 }}>
              See how the same concept differs across Indian, American, and British Sign Languages.
            </p>
          </div>
          {compareEntries.map((entry) => (
            <div key={entry.compareKey} className="card">
              <h3 style={{ margin: '0 0 12px' }}>
                {entry.titleEn}{' '}
                <span className="muted" style={{ fontWeight: 500 }}>
                  ({entry.titleHi})
                </span>
              </h3>
              <div className="compare-grid">
                {[entry.islSign, entry.aslSign, entry.bslSign].map((s, idx) => {
                  const code = (['ISL', 'ASL', 'BSL'] as const)[idx];
                  return (
                    <div key={code} className="card-subtle">
                      <div
                        style={{
                          display: 'flex',
                          justifyContent: 'space-between',
                          alignItems: 'center',
                          marginBottom: 6,
                        }}
                      >
                        <strong>{code}</strong>
                        {s && (
                          <span className="muted" style={{ fontSize: '0.76rem' }}>
                            {s.twoHanded ? '2-Hand' : '1-Hand'}
                          </span>
                        )}
                      </div>
                      {s ? (
                        <>
                          <p style={{ margin: '0 0 8px', fontSize: '0.86rem' }}>
                            {s.handshape}
                          </p>
                          <p className="muted" style={{ margin: '0 0 10px', fontSize: '0.8rem' }}>
                            <strong>Location:</strong> {s.location}
                          </p>
                          <button
                            className="btn btn-sm"
                            onClick={() => onSelectSign(s)}
                          >
                            View Full Guide
                          </button>
                        </>
                      ) : (
                        <p className="muted" style={{ margin: 0, fontSize: '0.85rem' }}>
                          Not in core pack
                        </p>
                      )}
                    </div>
                  );
                })}
              </div>
            </div>
          ))}
        </div>
      )}

      {activeSubTab === 'dictionary' && (
        <div style={{ display: 'grid', gap: 14 }}>
          <div className="card">
            <div
              style={{
                display: 'flex',
                gap: 12,
                flexWrap: 'wrap',
                alignItems: 'center',
              }}
            >
              <input
                type="search"
                className="input-field"
                style={{ flex: '1 1 240px' }}
                placeholder="Search English, Hindi, handshape, or category..."
                value={query}
                onChange={(e) => setQuery(e.target.value)}
              />
              <div className="lang-chip-group">
                {(['ALL', 'ISL', 'ASL', 'BSL'] as const).map((code) => (
                  <button
                    key={code}
                    className={`lang-chip ${langFilter === code ? 'active' : ''}`}
                    style={
                      langFilter === code
                        ? { background: 'var(--indigo)' }
                        : undefined
                    }
                    onClick={() => setLangFilter(code)}
                  >
                    {code}
                  </button>
                ))}
              </div>
            </div>
          </div>

          <div className="grid-3">
            {dictionaryResults.map((s) => (
              <div key={s.id} className="card" style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <span className="badge-pill" style={{ background: 'var(--indigo-soft)', color: 'var(--indigo)' }}>
                    {s.language} · {CATEGORY_LABELS[s.category][locale]}
                  </span>
                  <span className="muted" style={{ fontSize: '0.76rem' }}>
                    {s.twoHanded ? '2-Hand' : '1-Hand'}
                  </span>
                </div>
                <h4 style={{ margin: 0 }}>
                  {s.word} <span className="muted">({s.wordHindi})</span>
                </h4>
                <p className="muted" style={{ margin: 0, fontSize: '0.86rem', flex: 1 }}>
                  {locale === 'hi' ? s.explanationHindi : s.explanation}
                </p>
                <div style={{ display: 'flex', gap: 8 }}>
                  <button className="btn btn-sm btn-primary" onClick={() => onSelectSign(s)}>
                    Details
                  </button>
                  <button className="btn btn-sm" onClick={() => onOpenCamera(s)}>
                    <Camera size={14} /> Mirror
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {activeSubTab === 'sentence' && (
        <div style={{ display: 'grid', gap: 16 }}>
          <div className="card">
            <h2 style={{ margin: '0 0 6px' }}>
              {language} Sign Sentence Builder
            </h2>
            <p className="muted" style={{ margin: '0 0 14px' }}>
              Tap signs below to build a visual Topic–Comment / SOV sign sequence and preview English &amp; Hindi glosses.
            </p>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginBottom: 14 }}>
              {langSigns.map((s) => (
                <button
                  key={s.id}
                  className="btn btn-sm"
                  onClick={() => setSentenceTokens((prev) => [...prev, s])}
                >
                  + {s.word}
                </button>
              ))}
            </div>

            {sentencePreview ? (
              <div className="card-subtle">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
                  <strong>Sign Gloss Order:</strong>
                  <button
                    className="btn btn-sm"
                    onClick={() => setSentenceTokens([])}
                  >
                    <Trash2 size={14} /> Clear
                  </button>
                </div>
                <p style={{ margin: '0 0 8px', fontSize: '1.05rem', fontWeight: 700, color: 'var(--indigo)' }}>
                  {sentencePreview.gloss}
                </p>
                <p style={{ margin: '0 0 4px' }}>
                  <strong>English:</strong> {sentencePreview.english}
                </p>
                <p style={{ margin: 0 }}>
                  <strong>हिन्दी:</strong> {sentencePreview.hindi}
                </p>
              </div>
            ) : (
              <p className="muted" style={{ margin: 0 }}>
                Select 2–4 signs above to compose a phrase.
              </p>
            )}
          </div>
        </div>
      )}

      {activeSubTab === 'guides' && (
        <div className="grid-2">
          {guides.map((g) => (
            <div key={g.sectionIndex} className="card">
              <span
                className="badge-pill"
                style={{ background: 'var(--indigo-soft)', color: 'var(--indigo)', marginBottom: 8 }}
              >
                Section {g.sectionIndex} · {language}
              </span>
              <h3 style={{ margin: '0 0 6px' }}>
                {locale === 'hi' ? g.titleHi : g.titleEn}
              </h3>
              <p style={{ margin: '0 0 10px', fontSize: '0.92rem' }}>{g.summary}</p>
              <ul style={{ margin: '0 0 10px', paddingLeft: 18, fontSize: '0.88rem' }}>
                {g.keyPoints.map((kp, i) => (
                  <li key={i}>{kp}</li>
                ))}
              </ul>
              <div className="card-subtle" style={{ fontSize: '0.82rem' }}>
                <strong>Cross-language note:</strong> {g.languageDifferenceNote}
              </div>
            </div>
          ))}
        </div>
      )}

      {activeSubTab === 'emergency' && (
        <div style={{ display: 'grid', gap: 14 }}>
          <div
            className="card"
            style={{
              borderColor: 'var(--red)',
              background: 'var(--red-soft)',
            }}
          >
            <h2 style={{ margin: '0 0 6px' }}>
              {language} Emergency Sign Pack
            </h2>
            <p style={{ margin: 0 }}>
              Critical phrases for urgent help, hospital, doctor, and police communication.
            </p>
          </div>
          <div className="grid-2">
            {emergencyList.map((em) => {
              const target = ALL_SIGNS.find((s) => s.id === em.signId);
              return (
                <div key={em.id} className="card">
                  <span
                    className="badge-pill"
                    style={{ background: 'var(--red-soft)', color: 'var(--red)', marginBottom: 8 }}
                  >
                    {em.label}
                  </span>
                  <h3 style={{ margin: '0 0 4px' }}>{em.phraseEn}</h3>
                  <p className="muted" style={{ margin: '0 0 10px' }}>
                    {em.phraseHi}
                  </p>
                  <p style={{ margin: '0 0 12px', fontSize: '0.9rem' }}>
                    <strong>Quick Cue:</strong> {em.cue}
                  </p>
                  {target && (
                    <div style={{ display: 'flex', gap: 8 }}>
                      <button
                        className="btn btn-sm btn-primary"
                        onClick={() => onSelectSign(target)}
                      >
                        View Sign Steps
                      </button>
                      <button
                        className="btn btn-sm"
                        onClick={() => onOpenCamera(target)}
                      >
                        <Camera size={14} /> Practice
                      </button>
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
}
