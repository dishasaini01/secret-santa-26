"use client";

import React, { useState } from "react";
import Link from "next/link";
import {
  ReactionType,
  ReceivedLetterResponse,
  sendLetterReaction,
} from "@/lib/api";

const REACTIONS: { type: ReactionType; label: string; emoji: string }[] = [
  {
    type: "MADE_MY_DAY",
    label: "Made my Christmas a little better",
    emoji: "🎄",
  },
  {
    type: "NEEDED_THIS",
    label: "I really needed to hear this",
    emoji: "✨",
  },
  {
    type: "WARM_HEART",
    label: "Thank you, stranger",
    emoji: "🤍",
  },
];

interface Props {
  token: string;
  initialLetter: ReceivedLetterResponse;
}

export function LetterStationery({ token, initialLetter }: Props) {
  const [selected, setSelected] = useState<ReactionType | null>(
    initialLetter.reaction
  );
  const [thankYouMessage, setThankYouMessage] = useState<string | null>(
    initialLetter.reaction
      ? "Your anonymous warmth has been recorded."
      : null
  );
  const [submitting, setSubmitting] = useState(false);

  async function handleReact(reaction: ReactionType) {
    if (submitting) return;
    setSubmitting(true);
    try {
      const res = await sendLetterReaction(token, reaction);
      setSelected(res.reaction);
      setThankYouMessage(res.thankYouMessage);
    } catch {
      setThankYouMessage("Could not save your reaction right now.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="mx-auto max-w-xl px-4 py-10 sm:py-14">
      <header className="mb-8 flex items-center justify-between text-sm">
        <Link
          href="/"
          className="text-lg font-bold tracking-tight text-[#F7F3EA] hover:opacity-90"
        >
          dear stranger.
        </Link>
        <span className="text-[11px] uppercase tracking-[0.16em] text-[#C7D8CD]">
          DECEMBER 25 ✳
        </span>
      </header>

      {/* Digital stationery letter */}
      <article className="stationery-paper relative overflow-hidden rounded-[24px] border border-[#E5D7C3] p-7 sm:p-10 text-[#193B2C] shadow-[0_28px_70px_rgba(0,0,0,0.35)]">
        {/* Top-right snowflake postmark */}
        <div
          className="pointer-events-none absolute right-6 top-6 opacity-35"
          aria-hidden="true"
        >
          <svg width="56" height="56" viewBox="0 0 64 64" fill="none">
            <circle
              cx="32"
              cy="32"
              r="28"
              stroke="#79A9C4"
              strokeWidth="1.5"
              strokeDasharray="3 2"
            />
            <path
              d="M32 14V50M16.4 23L47.6 41M16.4 41L47.6 23"
              stroke="#79A9C4"
              strokeWidth="1.5"
              strokeLinecap="round"
            />
          </svg>
        </div>

        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-[#6B7B72]">
          A Christmas letter from a stranger
        </p>

        <h1 className="mt-3 font-[family-name:var(--font-serif)] text-2xl sm:text-[28px] font-semibold text-[#193B2C]">
          Dear stranger,
        </h1>

        <div className="mt-6 whitespace-pre-line font-[family-name:var(--font-serif)] text-[16.5px] leading-[1.85] text-[#223B2F]">
          {initialLetter.content}
        </div>

        <div className="mt-8 border-t border-[#E6DAC8] pt-5 text-xs text-[#6B7B72]">
          No sender name. No reply thread. Just someone out there wishing you
          well.
        </div>

        {initialLetter.noteToSelf && (
          <div className="mt-6 rounded-2xl border-l-4 border-[#E56B6B] bg-[#F2E7D8] p-4">
            <p className="text-[11px] font-semibold uppercase tracking-[0.14em] text-[#7A5E50]">
              A quiet note you left for yourself
            </p>
            <p className="mt-1.5 whitespace-pre-line font-[family-name:var(--font-serif)] text-sm italic leading-relaxed text-[#2C473A]">
              {initialLetter.noteToSelf}
            </p>
          </div>
        )}
      </article>

      {/* Anonymous reaction box */}
      <section className="mt-6 rounded-2xl border border-white/15 bg-white/[0.08] p-6 text-center backdrop-blur-xs">
        <p className="text-sm font-medium text-[#F7F3EA]">
          Want to send a quiet thank-you into the universe?
        </p>
        <p className="mt-1 text-xs text-[#C7D8CD]">
          This never reveals your identity or contacts the sender — it simply
          lets them know their words mattered.
        </p>

        <div className="mt-4 flex flex-wrap justify-center gap-2.5">
          {REACTIONS.map((item) => {
            const active = selected === item.type;
            return (
              <button
                key={item.type}
                type="button"
                disabled={submitting}
                onClick={() => handleReact(item.type)}
                className={`inline-flex items-center gap-1.5 rounded-full px-4 py-2 text-xs font-semibold transition cursor-pointer ${
                  active
                    ? "bg-[#F5ECE0] text-[#193B2C] shadow-sm"
                    : "border border-white/20 bg-white/10 text-[#F7F3EA] hover:bg-white/20"
                }`}
              >
                <span aria-hidden="true">{item.emoji}</span>
                <span>{item.label}</span>
              </button>
            );
          })}
        </div>

        {thankYouMessage && (
          <p className="mt-3.5 text-xs font-medium text-[#D8EBDF]">
            {thankYouMessage}
          </p>
        )}
      </section>
    </div>
  );
}
