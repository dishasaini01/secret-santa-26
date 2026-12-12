import React from "react";

export function EnvelopeIllustration({
  className = "",
}: {
  className?: string;
}) {
  return (
    <div
      className={`animate-gentle-float select-none ${className}`}
      aria-hidden="true"
    >
      <svg
        viewBox="0 0 380 230"
        fill="none"
        xmlns="http://www.w3.org/2000/svg"
        className="w-full h-auto drop-shadow-[0_14px_28px_rgba(0,0,0,0.28)]"
      >
        {/* Envelope body */}
        <rect
          x="14"
          y="16"
          width="352"
          height="198"
          rx="20"
          fill="#F1E0C4"
        />
        {/* Subtle inner fold shading */}
        <path
          d="M20 26L180 124C186 128 194 128 200 124L360 26"
          stroke="#E4CFAF"
          strokeWidth="2.5"
          strokeLinecap="round"
        />
        <path
          d="M24 202L134 114M356 202L246 114"
          stroke="#E7D4B6"
          strokeWidth="2"
          strokeLinecap="round"
        />

        {/* Light-blue snowflake postmark stamp (bottom-left, matching mockup) */}
        <g opacity="0.72" transform="translate(82, 152) rotate(-10)">
          <circle
            cx="0"
            cy="0"
            r="34"
            stroke="#8EBAD1"
            strokeWidth="2"
            strokeDasharray="3 2"
          />
          <circle cx="0" cy="0" r="24" stroke="#8EBAD1" strokeWidth="1.5" />
          {/* Snowflake spokes */}
          <path
            d="M0 -18V18M-15.6 -9L15.6 9M-15.6 9L15.6 -9"
            stroke="#8EBAD1"
            strokeWidth="1.75"
            strokeLinecap="round"
          />
          <path
            d="M-4 -13L0 -9L4 -13M-4 13L0 9L4 13M-13 -3L-9 -5L-11 -9M13 3L9 5L11 9M-11 9L-9 5L-13 3M11 -9L9 -5L13 -3"
            stroke="#8EBAD1"
            strokeWidth="1.4"
            strokeLinecap="round"
            strokeLinejoin="round"
          />
        </g>

        {/* Evergreen pine sprig tucked under the twine */}
        <g transform="translate(110, 14) rotate(16)">
          {/* Pine needles */}
          <g stroke="#558246" strokeWidth="3.2" strokeLinecap="round">
            <path d="M22 18L6 6M28 24L10 16M35 31L14 27M44 40L21 38M53 48L29 49M63 57L38 60M73 66L48 71M84 76L59 83M96 86L72 95M108 97L85 107M120 107L99 118M132 117L114 129" />
            <path d="M25 14L34 -2M33 21L46 6M42 29L58 14M52 38L70 23M62 47L82 32M72 56L93 41M83 66L104 52M94 76L115 63M106 86L127 74M118 97L138 86M130 107L149 98" />
          </g>
          {/* Main woody stem */}
          <path
            d="M14 12C54 44 102 88 152 128"
            stroke="#6E4735"
            strokeWidth="4.5"
            strokeLinecap="round"
          />
          {/* Little red winter berries */}
          <circle cx="26" cy="22" r="5" fill="#D95757" />
          <circle cx="38" cy="14" r="4.2" fill="#E36868" />
          <circle cx="98" cy="78" r="4.5" fill="#D95757" />
        </g>

        {/* Coral-red twine ribbons across the envelope */}
        <path
          d="M14 82C118 76 262 76 366 84"
          stroke="#EC6E6E"
          strokeWidth="3.5"
          strokeLinecap="round"
        />
        <path
          d="M210 16C205 84 205 152 212 214"
          stroke="#EC6E6E"
          strokeWidth="3.5"
          strokeLinecap="round"
        />

        {/* Twine bow in the center */}
        <g transform="translate(208, 80)">
          {/* Bow loops */}
          <path
            d="M0 0C-26 -24 -52 -16 -46 4C-42 18 -14 12 0 0Z"
            stroke="#EC6E6E"
            strokeWidth="3.5"
            fill="none"
            strokeLinejoin="round"
          />
          <path
            d="M0 0C28 -22 54 -14 48 6C44 20 14 12 0 0Z"
            stroke="#EC6E6E"
            strokeWidth="3.5"
            fill="none"
            strokeLinejoin="round"
          />
          {/* Trailing twine tails */}
          <path
            d="M-2 2C-16 24 -36 42 -58 54"
            stroke="#EC6E6E"
            strokeWidth="3.2"
            strokeLinecap="round"
          />
          <path
            d="M3 2C18 26 42 42 64 56"
            stroke="#EC6E6E"
            strokeWidth="3.2"
            strokeLinecap="round"
          />
          {/* Center knot */}
          <circle cx="0" cy="0" r="5.5" fill="#E05C5C" />
        </g>
      </svg>
    </div>
  );
}
