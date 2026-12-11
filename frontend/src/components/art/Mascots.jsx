// Mascot PawMew vẽ bằng SVG: mèo và chó
const INK = "#49362f";
const line = { stroke: INK, strokeWidth: 4, strokeLinejoin: "round", strokeLinecap: "round" };

function Eyes({ y, sleepy }) {
  if (sleepy) {
    return <path d={`M66 ${y}q9 8 18 0M116 ${y}q9 8 18 0`} fill="none" {...line} />;
  }
  return (
    <g className="blink">
      {[75, 125].map((x) => (
        <g key={x}>
          <ellipse cx={x} cy={y} rx="7" ry="9" fill={INK} />
          <circle cx={x + 2.5} cy={y - 3} r="2.8" fill="#fff" />
        </g>
      ))}
    </g>
  );
}

function Blush({ y }) {
  return (
    <g fill="#ff9db2" opacity="0.75">
      <ellipse cx="56" cy={y} rx="11" ry="6" />
      <ellipse cx="144" cy={y} rx="11" ry="6" />
    </g>
  );
}

export function CatHead({ fur = "#ffd3b6", sleepy = false }) {
  return (
    <g>
      <path d="M40 80V22q2-9 11-4l40 30zM160 80V22q-2-9-11-4l-40 30z" fill={fur} {...line} />
      <path d="M49 58V32l24 18zM151 58V32l-24 18z" fill="#ffb7c5" />
      <ellipse cx="100" cy="98" rx="68" ry="57" fill={fur} {...line} />
      <path d="M100 45v16M82 48l4 13M118 48l-4 13" fill="none" stroke={INK} strokeOpacity="0.25" strokeWidth="6" strokeLinecap="round" />
      <Eyes y={98} sleepy={sleepy} />
      <Blush y={117} />
      <path d="M94 111h12l-6 7z" fill="#ff8fa8" {...line} strokeWidth="3" />
      <path d="M100 119q-6 10-14 3M100 119q6 10 14 3" fill="none" {...line} strokeWidth="3" />
      <path d="M40 106l-26-5M41 119l-25 5M160 106l26-5M159 119l25 5" fill="none" {...line} strokeWidth="3" />
    </g>
  );
}

export function DogHead({ fur = "#fff", ear = "#c99a7b", sleepy = false }) {
  return (
    <g>
      <ellipse cx="100" cy="95" rx="63" ry="59" fill={fur} {...line} />
      <ellipse cx="125" cy="87" rx="21" ry="23" fill={ear} opacity="0.45" />
      <path d="M54 48C24 44 6 94 20 128c9 20 31 12 36-14 5-24 15-56-2-66zM146 48c30-4 48 46 34 80-9 20-31 12-36-14-5-24-15-56 2-66z" fill={ear} {...line} />
      <ellipse cx="100" cy="122" rx="34" ry="26" fill="#fff" />
      <Eyes y={90} sleepy={sleepy} />
      <Blush y={114} />
      {!sleepy && <path d="M91 128q0 18 9 18t9-18z" fill="#ff8fa8" {...line} strokeWidth="3" />}
      <ellipse cx="100" cy="109" rx="11" ry="8" fill={INK} />
      <path d="M100 116v8q-8 9-17 2M100 124q8 9 17 2" fill="none" {...line} strokeWidth="3" />
    </g>
  );
}

function Body({ fur, tail, children }) {
  return (
    <>
      <g className="wag" fill="none" strokeLinecap="round">
        <path d={tail} stroke={INK} strokeWidth="26" />
        <path d={tail} stroke={fur} strokeWidth="18" />
      </g>
      <path d="M52 234c-10-58 12-96 48-96s58 38 48 96z" fill={fur} {...line} />
      <ellipse cx="100" cy="200" rx="26" ry="30" fill="#fff" opacity="0.7" />
      <ellipse cx="79" cy="232" rx="18" ry="12" fill={fur} {...line} />
      <ellipse cx="121" cy="232" rx="18" ry="12" fill={fur} {...line} />
      {children}
    </>
  );
}

function Collar({ color }) {
  return (
    <g>
      <path d="M66 148q34 20 68 0" fill="none" stroke={color} strokeWidth="10" strokeLinecap="round" />
      <circle cx="100" cy="167" r="10" fill="#ffd966" {...line} strokeWidth="3" />
    </g>
  );
}

export function Cat({ className, fur = "#ffd3b6", sleepy = false }) {
  return (
    <svg viewBox="0 0 200 248" aria-hidden="true" className={className}>
      <Body fur={fur} tail="M142 218c40 6 52-34 30-58">
        <CatHead fur={fur} sleepy={sleepy} />
        <Collar color="#a996f0" />
      </Body>
    </svg>
  );
}

export function Dog({ className, fur = "#fff", ear = "#c99a7b", sleepy = false }) {
  return (
    <svg viewBox="0 0 200 248" aria-hidden="true" className={className}>
      <Body fur={fur} tail="M142 214c30-2 40-22 34-44">
        <DogHead fur={fur} ear={ear} sleepy={sleepy} />
        <Collar color="#ff8fa8" />
      </Body>
    </svg>
  );
}

export function CatFace({ className, ...props }) {
  return (
    <svg viewBox="0 0 200 170" aria-hidden="true" className={className}>
      <CatHead {...props} />
    </svg>
  );
}

export function DogFace({ className, ...props }) {
  return (
    <svg viewBox="0 10 200 160" aria-hidden="true" className={className}>
      <DogHead {...props} />
    </svg>
  );
}
