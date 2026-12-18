import { Camera, CheckCircle2, Sparkles, X } from 'lucide-react';
import { CATEGORY_LABELS, LANGUAGES } from '../data/signData';
import type { Locale, SignItem } from '../types';

interface Props {
  sign: SignItem | null;
  locale: Locale;
  isPracticed: boolean;
  isMastered: boolean;
  onClose: () => void;
  onPractice: (sign: SignItem) => void;
  onMaster: (sign: SignItem) => void;
  onOpenCamera: (sign: SignItem) => void;
}

export function SignDetailModal({
  sign,
  locale,
  isPracticed,
  isMastered,
  onClose,
  onPractice,
  onMaster,
  onOpenCamera,
}: Props) {
  if (!sign) return null;
  const meta = LANGUAGES[sign.language];
  const cat = CATEGORY_LABELS[sign.category];

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true" onClick={onClose}>
      <div className="modal-panel" onClick={(e) => e.stopPropagation()}>
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'flex-start',
            gap: 12,
            marginBottom: 16,
          }}
        >
          <div>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginBottom: 8 }}>
              <span
                className="badge-pill"
                style={{ background: meta.accentBg, color: 'var(--ink)' }}
              >
                {sign.language}
              </span>
              <span
                className="badge-pill"
                style={{ background: 'var(--surface-alt)' }}
              >
                {locale === 'hi' ? cat.hi : cat.en}
              </span>
              <span
                className="badge-pill"
                style={{ background: 'var(--indigo-soft)', color: 'var(--indigo)' }}
              >
                {sign.twoHanded ? 'Two-Handed' : 'One-Handed'}
              </span>
              <span
                className="badge-pill"
                style={{ background: 'var(--surface-alt)' }}
              >
                {sign.difficulty}
              </span>
            </div>
            <h2 style={{ margin: 0, fontSize: '1.5rem' }}>
              {sign.word}{' '}
              <span className="muted" style={{ fontWeight: 500, fontSize: '1.1rem' }}>
                ({sign.wordHindi})
              </span>
            </h2>
          </div>
          <button className="btn btn-sm" onClick={onClose} aria-label="Close">
            <X size={16} />
          </button>
        </div>

        <p style={{ margin: '0 0 16px', lineHeight: 1.55 }}>
          {locale === 'hi' ? sign.explanationHindi : sign.explanation}
        </p>

        <div className="card-subtle" style={{ marginBottom: 16 }}>
          <h4 style={{ margin: '0 0 10px' }}>
            {locale === 'hi' ? 'संकेत के पाँच अंग' : '5 Parameters of This Sign'}
          </h4>
          <div style={{ display: 'grid', gap: 8, fontSize: '0.9rem' }}>
            <div>
              <strong>Handshape:</strong> {sign.handshape}
            </div>
            <div>
              <strong>Location:</strong> {sign.location}
            </div>
            <div>
              <strong>Movement:</strong> {sign.movement}
            </div>
            <div>
              <strong>Palm Orientation:</strong> {sign.palmOrientation}
            </div>
            <div>
              <strong>Facial Expression:</strong> {sign.facialExpression}
            </div>
          </div>
        </div>

        {sign.motionSteps.length > 0 && (
          <div style={{ marginBottom: 16 }}>
            <h4 style={{ margin: '0 0 8px' }}>
              {locale === 'hi' ? 'चरणबद्ध अभ्यास' : 'Step-by-Step Motion'}
            </h4>
            <ol style={{ margin: 0, paddingLeft: 20, display: 'grid', gap: 6 }}>
              {sign.motionSteps.map((step, i) => (
                <li key={i}>{step}</li>
              ))}
            </ol>
          </div>
        )}

        {sign.hints.length > 0 && (
          <div
            className="card-subtle"
            style={{ background: 'var(--yellow-soft)', marginBottom: 14 }}
          >
            <strong>{locale === 'hi' ? 'अभ्यास सुझाव:' : 'Practice Tips:'}</strong>
            <ul style={{ margin: '6px 0 0', paddingLeft: 18 }}>
              {sign.hints.map((h, i) => (
                <li key={i}>{h}</li>
              ))}
            </ul>
          </div>
        )}

        {sign.regionalVariation && (
          <p className="muted" style={{ fontSize: '0.84rem', margin: '0 0 10px' }}>
            <strong>Regional Note:</strong> {sign.regionalVariation}
          </p>
        )}

        <p className="muted" style={{ fontSize: '0.78rem', margin: '0 0 18px' }}>
          Source: {sign.sourceAttribution}
        </p>

        <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
          <button
            className="btn btn-primary"
            onClick={() => onOpenCamera(sign)}
          >
            <Camera size={16} />
            {locale === 'hi' ? 'कैमरा मिरर में अभ्यास करें' : 'Open Camera Mirror'}
          </button>
          <button
            className="btn"
            onClick={() => onPractice(sign)}
          >
            <Sparkles size={16} />
            {isPracticed ? 'Practiced (+10 XP)' : 'Mark Practiced (+25 XP)'}
          </button>
          <button
            className="btn btn-teal"
            onClick={() => onMaster(sign)}
          >
            <CheckCircle2 size={16} />
            {isMastered ? 'Mastered' : 'Mark Mastered (+50 XP)'}
          </button>
        </div>
      </div>
    </div>
  );
}
