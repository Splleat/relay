import { NavLink } from 'react-router';

export function DmRailButton() {
    return (
        <NavLink
            to="/dms"
            title="다이렉트 메시지"
            aria-label="다이렉트 메시지"
            className={({ isActive }) =>
                `flex size-11 shrink-0 items-center justify-center transition-all ${
                    isActive
                        ? 'rounded-xl bg-accent text-accent-fg'
                        : 'rounded-2xl bg-rail-item text-rail-fg hover:rounded-xl hover:text-white'
                }`
            }
        >
            <svg
                viewBox="0 0 24 24"
                className="size-5"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
            >
                <path d="M21 12a8 8 0 0 1-11.8 7L3 21l2-6.2A8 8 0 1 1 21 12z" />
            </svg>
        </NavLink>
    );
}
