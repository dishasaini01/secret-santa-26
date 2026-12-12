"use client";

import React, { useMemo, useState } from "react";
import {
  ApiClientError,
  submitLetter,
  SubmitLetterResponse,
} from "@/lib/api";

const MIN_LENGTH = 100;
const MAX_LENGTH = 1000;
const MAX_NOTE_LENGTH = 500;

interface Props {
  submissionsOpen: boolean;
  onSuccess: (response: SubmitLetterResponse) => void;
}

export function LetterComposer({ submissionsOpen, onSuccess }: Props) {
  const [content, setContent] = useState("");
  const [email, setEmail] = useState("");
  const [showNoteToSelf, setShowNoteToSelf] = useState(false);
  const [noteToSelf, setNoteToSelf] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const normalizedLength = useMemo(() => content.trim().length, [content]);
  const noteLength = useMemo(() => noteToSelf.trim().length, [noteToSelf]);

  const isLengthValid =
    normalizedLength >= MIN_LENGTH && normalizedLength <= MAX_LENGTH;

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);

    if (normalizedLength < MIN_LENGTH) {
      setError(
        `Your letter is ${normalizedLength} characters. Please write at least ${MIN_LENGTH} characters so it feels like a warm note to a stranger.`
      );
      return;
    }

    if (normalizedLength > MAX_LENGTH) {
      setError(`Please keep your letter within ${MAX_LENGTH} characters.`);
      return;
    }

    if (!email.trim()) {
      setError(
        "Please enter your email address so we can send you a letter on December 25."
      );
      return;
    }

    if (noteLength > MAX_NOTE_LENGTH) {
      setError(
        `Your note to yourself must be ${MAX_NOTE_LENGTH} characters or fewer.`
      );
      return;
    }

    setSubmitting(true);
    try {
      const response = await submitLetter({
        content,
        email,
        noteToSelf: showNoteToSelf && noteLength > 0 ? noteToSelf : undefined,
      });
      onSuccess(response);
    } catch (err) {
      if (err instanceof ApiClientError) {
        setError(err.message);
      } else {
        setError(
          "We couldn't reach the mailbox right now. Please try again in a moment."
        );
      }
    } finally {
      setSubmitting(false);
    }
  }

  if (!submissionsOpen) {
    return (
      <div className="rounded-[24px] bg-[#F5ECE0] p-7 sm:p-8 text-[#193B2C] shadow-[0_24px_60px_rgba(0,0,0,0.3)]">
        <h2 className="text-2xl font-bold tracking-tight">
          The mailbox is sealed for Christmas.
        </h2>
        <p className="mt-3 text-[15px] leading-relaxed text-[#354E41]">
          Submissions for this year have closed while letters are being
          quietly paired for December 25 delivery. Check your inbox on Christmas
          Day if you dropped a letter in earlier.
        </p>
      </div>
    );
  }

  return (
    <form
      onSubmit={handleSubmit}
      noValidate
      className="rounded-[24px] bg-[#F5ECE0] p-6 sm:p-7 text-[#193B2C] shadow-[0_24px_60px_rgba(0,0,0,0.3)]"
    >
      <h2 className="text-[26px] font-bold tracking-tight text-[#193B2C]">
        Dear stranger,
      </h2>

      <p className="mt-2.5 text-[15px] leading-[1.55] text-[#4E5A52]">
        If there&apos;s something you&apos;ve been wanting to tell someone, a
        little wisdom you&apos;ve learned, a reminder someone needs, or simply a
        few kind words...
      </p>

      <p className="mt-2.5 text-[13.5px] font-medium text-[#56645B]">
        Write it here. Someone will receive it on Christmas.
      </p>

      {/* Main letter textarea */}
      <div className="mt-3">
        <label htmlFor="letter-content" className="sr-only">
          Your anonymous letter to a stranger
        </label>
        <textarea
          id="letter-content"
          rows={6}
          value={content}
          onChange={(e) => {
            setContent(e.target.value);
            if (error) setError(null);
          }}
          placeholder="Start writing your letter..."
          maxLength={1200}
          className="w-full resize-y rounded-2xl border border-[#E7DAC7] bg-white px-4 py-3.5 text-[15px] leading-relaxed text-[#1E352A] placeholder:text-[#9CA39E] focus:border-[#193B2C] focus:outline-none focus:ring-2 focus:ring-[#193B2C]/15 transition"
        />

        <div className="mt-1.5 flex items-center justify-between text-xs">
          <span
            className={
              normalizedLength === 0
                ? "text-[#7A847D]"
                : normalizedLength < MIN_LENGTH
                  ? "text-[#9A5B32]"
                  : normalizedLength > MAX_LENGTH
                    ? "text-[#B84A39] font-medium"
                    : "text-[#2D6249] font-medium"
            }
          >
            {normalizedLength < MIN_LENGTH
              ? `${MIN_LENGTH - normalizedLength} more characters to reach ${MIN_LENGTH} min`
              : normalizedLength > MAX_LENGTH
                ? `${normalizedLength - MAX_LENGTH} characters over the ${MAX_LENGTH} limit`
                : "Ready to send"}
          </span>
          <span className="tabular-nums text-[#7A847D]">
            {normalizedLength} / {MAX_LENGTH}
          </span>
        </div>
      </div>

      {/* Optional "A little note to yourself" */}
      <div className="mt-4">
        <button
          type="button"
          onClick={() => setShowNoteToSelf((prev) => !prev)}
          className="inline-flex items-center gap-1.5 text-xs font-medium text-[#365947] hover:text-[#193B2C] underline decoration-[#365947]/35 underline-offset-4 transition cursor-pointer"
        >
          <span>{showNoteToSelf ? "−" : "+"}</span>
          <span>
            A little note to yourself (optional)
          </span>
        </button>

        {showNoteToSelf && (
          <div className="mt-2.5 rounded-xl border border-[#E3D5C1] bg-[#EFE3D2]/70 p-3.5">
            <label
              htmlFor="note-to-self"
              className="block text-xs font-medium text-[#3B4F44]"
            >
              Write something you wish someone had told you. Only you will see
              it inside your December 25 email.
            </label>
            <textarea
              id="note-to-self"
              rows={2}
              value={noteToSelf}
              onChange={(e) => setNoteToSelf(e.target.value)}
              placeholder="A gentle reminder for future you..."
              maxLength={MAX_NOTE_LENGTH}
              className="mt-2 w-full resize-none rounded-xl border border-[#DFD0BA] bg-white/95 px-3 py-2 text-sm text-[#1E352A] placeholder:text-[#9CA39E] focus:border-[#193B2C] focus:outline-none"
            />
            <div className="mt-1 text-right text-[11px] tabular-nums text-[#7A847D]">
              {noteLength} / {MAX_NOTE_LENGTH}
            </div>
          </div>
        )}
      </div>

      {/* Email address input */}
      <div className="mt-4">
        <label
          htmlFor="participant-email"
          className="block text-xs font-semibold uppercase tracking-wider text-[#4C5C53]"
        >
          Your email (for your Christmas letter)
        </label>
        <input
          id="participant-email"
          type="email"
          required
          autoComplete="email"
          value={email}
          onChange={(e) => {
            setEmail(e.target.value);
            if (error) setError(null);
          }}
          placeholder="you@example.com"
          className="mt-1.5 w-full rounded-xl border border-[#E7DAC7] bg-white px-4 py-2.5 text-[15px] text-[#1E352A] placeholder:text-[#9CA39E] focus:border-[#193B2C] focus:outline-none focus:ring-2 focus:ring-[#193B2C]/15 transition"
        />
        <p className="mt-1.5 text-[11.5px] leading-snug text-[#68756E]">
          Never shown to anyone. Used once on December 25, then deleted after
          January 15.
        </p>
      </div>

      {error && (
        <div
          role="alert"
          className="mt-4 rounded-xl border border-[#D97268]/40 bg-[#FBECEB] px-3.5 py-2.5 text-[13px] leading-snug text-[#8D3229]"
        >
          {error}
        </div>
      )}

      <button
        type="submit"
        disabled={submitting}
        className={`mt-5 flex w-full items-center justify-center gap-2 rounded-xl px-5 py-3.5 text-[15.5px] font-semibold text-[#F7F3EA] shadow-sm transition cursor-pointer ${
          submitting
            ? "bg-[#2C5240] opacity-80 cursor-wait"
            : isLengthValid
              ? "bg-[#193B2C] hover:bg-[#224F3B] active:scale-[0.99]"
              : "bg-[#193B2C]/90 hover:bg-[#193B2C]"
        }`}
      >
        <span>{submitting ? "Sealing your letter..." : "Send a little kindness"}</span>
        <span aria-hidden="true" className="text-base leading-none">
          ✉
        </span>
      </button>
    </form>
  );
}
