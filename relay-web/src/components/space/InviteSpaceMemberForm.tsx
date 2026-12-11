import { useActionState, useId } from 'react';
import type { FormState } from '../../types/common.ts';
import { inviteSpaceMember } from '../../api/space.ts';
import { getErrorMessage } from '../../api/errors.ts';

export function InviteSpaceMemberForm({
    spaceId,
    onInvite,
}: {
    spaceId: string;
    onInvite: () => void;
}) {
    const [state, action, isPending] = useActionState(
        async (_prevState: FormState, formData: FormData) => {
            const inviteeEmail = formData.get('inviteeEmail') as string;

            try {
                await inviteSpaceMember(spaceId, { inviteeEmail });

                onInvite();

                return { error: null };
            } catch (error) {
                const errorMessage = getErrorMessage(error);

                return { error: errorMessage };
            }
        },
        { error: null },
    );

    const id = useId();

    return (
        <div>
            <h2 className="text-lg font-semibold">멤버 초대</h2>
            <form action={action} className="mt-4 flex flex-col gap-4">
                <div>
                    <label htmlFor={id} className="field-label">
                        이메일
                    </label>
                    <input
                        id={id}
                        name="inviteeEmail"
                        type="email"
                        required
                        className="input"
                    />
                </div>
                {state.error && <p className="form-error">{state.error}</p>}
                <button
                    type="submit"
                    disabled={isPending}
                    className="btn-primary self-end"
                >
                    {isPending ? '초대 중...' : '초대'}
                </button>
            </form>
        </div>
    );
}
