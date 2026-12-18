import { useMemo, useState } from 'react';
import { Camera, CheckCircle2, HelpCircle, RotateCcw } from 'lucide-react';
import { getSignsForLanguage } from '../data/signData';
import type { Locale, SignItem, SignLanguageCode } from '../types';

interface Props {
  language: SignLanguageCode;
  locale: Locale;
  onSelectSign: (sign: SignItem) => void;
  onOpenCamera: (sign: SignItem) => void;
  onAwardXp: (sign: SignItem, xp: number) => void;
}

export function PracticeQuizView({
  language,
  locale,
  onSelectSign,
  onOpenCamera,
  onAwardXp,
}: Props) {
  const signs = useMemo(() => getSignsForLanguage(language), [language]);
  const [questionIdx, setQuestionIdx] = useState(0);
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [score, setScore] = useState(0);
  const [answeredCount, setAnsweredCount] = useState(0);

  const currentSign = signs[questionIdx % signs.length];

  const options = useMemo(() => {
    const distractors = signs
      .filter((s) => s.id !== currentSign.id)
      .slice(0, 3);
    const all = [currentSign, ...distractors];
    return all.sort((a, b) => a.word.localeCompare(b.word));
  }, [signs, currentSign]);

  const handleChoose = (optId: string) => {
    if (selectedId) return;
    setSelectedId(optId);
    setAnsweredCount((c) => c + 1);
    if (optId === currentSign.id) {
      setScore((s) => s + 1);
      onAwardXp(currentSign, 20);
    }
  };

  const handleNext = () => {
    setSelectedId(null);
    setQuestionIdx((i) => (i + 1) % signs.length);
  };

  return (
    <div style={{ display: 'grid', gap: 18 }}>
      <div className="card">
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            gap: 12,
            flexWrap: 'wrap',
            marginBottom: 14,
          }}
        >
          <div>
            <h2 style={{ margin: 0 }}>
              {locale === 'hi'
                ? `${language} संकेत पहचान प्रश्नोत्तरी`
                : `${language} Sign Recognition Quiz`}
            </h2>
            <p className="muted" style={{ margin: '4px 0 0' }}>
              Match the handshape, location, and movement clues to the right sign (+20 XP per correct answer).
            </p>
          </div>
          <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
            <span
              className="badge-pill"
              style={{ background: 'var(--teal-soft)', color: 'var(--teal-text)' }}
            >
              Score: {score}/{answeredCount}
            </span>
            <button
              className="btn btn-sm"
              onClick={() => {
                setSelectedId(null);
                setQuestionIdx(0);
                setScore(0);
                setAnsweredCount(0);
              }}
            >
              <RotateCcw size={14} /> Reset
            </button>
          </div>
        </div>

        <div className="card-subtle" style={{ marginBottom: 16 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 8 }}>
            <HelpCircle size={18} color="var(--indigo)" />
            <strong>Which {language} sign matches these clues?</strong>
          </div>
          <p style={{ margin: '4px 0' }}>
            <strong>Handshape:</strong> {currentSign.handshape}
          </p>
          <p style={{ margin: '4px 0' }}>
            <strong>Location:</strong> {currentSign.location}
          </p>
          <p style={{ margin: '4px 0' }}>
            <strong>Movement:</strong> {currentSign.movement}
          </p>
          <p style={{ margin: '4px 0' }}>
            <strong>Hands:</strong> {currentSign.twoHanded ? 'Two-handed' : 'One-handed'}
          </p>
        </div>

        <div className="grid-2" style={{ marginBottom: 14 }}>
          {options.map((opt) => {
            const isPicked = selectedId === opt.id;
            const isCorrect = opt.id === currentSign.id;
            let bg = 'var(--surface)';
            let border = 'var(--outline)';
            if (selectedId) {
              if (isCorrect) {
                bg = 'var(--teal-soft)';
                border = 'var(--teal)';
              } else if (isPicked) {
                bg = 'var(--red-soft)';
                border = 'var(--red)';
              }
            }
            return (
              <button
                key={opt.id}
                className="btn"
                style={{
                  justifyContent: 'space-between',
                  padding: '14px 16px',
                  background: bg,
                  borderColor: border,
                }}
                onClick={() => handleChoose(opt.id)}
              >
                <span>
                  {opt.word}{' '}
                  <span className="muted" style={{ fontWeight: 400 }}>
                    ({opt.wordHindi})
                  </span>
                </span>
                {selectedId && isCorrect && (
                  <CheckCircle2 size={18} color="var(--teal-text)" />
                )}
              </button>
            );
          })}
        </div>

        {selectedId && (
          <div
            className="card-subtle"
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              gap: 12,
              flexWrap: 'wrap',
            }}
          >
            <div>
              <strong>
                {selectedId === currentSign.id ? 'Correct! +20 XP' : `Answer: ${currentSign.word}`}
              </strong>
              <p className="muted" style={{ margin: '4px 0 0', fontSize: '0.88rem' }}>
                {locale === 'hi' ? currentSign.explanationHindi : currentSign.explanation}
              </p>
            </div>
            <div style={{ display: 'flex', gap: 8 }}>
              <button
                className="btn btn-sm"
                onClick={() => onOpenCamera(currentSign)}
              >
                <Camera size={14} /> Try in Mirror
              </button>
              <button className="btn btn-primary btn-sm" onClick={handleNext}>
                Next Sign
              </button>
            </div>
          </div>
        )}
      </div>

      <div className="card">
        <h3 style={{ margin: '0 0 12px' }}>
          {locale === 'hi'
            ? `${language} कैमरा मिरर अभ्यास`
            : `Quick ${language} Camera Mirror Practice`}
        </h3>
        <div className="grid-3">
          {signs.slice(0, 6).map((s) => (
            <div key={s.id} className="card-subtle">
              <div style={{ fontWeight: 700, marginBottom: 4 }}>
                {s.word} <span className="muted">({s.wordHindi})</span>
              </div>
              <p className="muted" style={{ fontSize: '0.84rem', margin: '0 0 10px' }}>
                {s.motionSteps[0] ?? s.movement}
              </p>
              <div style={{ display: 'flex', gap: 8 }}>
                <button
                  className="btn btn-sm btn-primary"
                  onClick={() => onOpenCamera(s)}
                >
                  <Camera size={14} /> Mirror
                </button>
                <button className="btn btn-sm" onClick={() => onSelectSign(s)}>
                  Guide
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
