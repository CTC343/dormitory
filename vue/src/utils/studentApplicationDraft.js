const PREFIX = 'dormitory:student-application:v1:';

function studentAccount() {
    try {
        if (JSON.parse(sessionStorage.getItem('identity')) !== 'stu') return '';
        return JSON.parse(sessionStorage.getItem('user'))?.username || '';
    } catch (error) { return ''; }
}

// Cache only editable application fields; identity and room information stay server-owned.
export function createStudentApplicationDraft({name, fields, extras = []}) {
    return {
        data() {
            return {applicationDraftState: '', applicationDraftDisposed: false};
        },
        computed: {
            applicationDraftMessage() {
                return {
                    restored: '已恢复上次未提交的草稿，可以继续填写。',
                    saved: '草稿已自动保存，刷新或切换页面后可以继续填写。',
                    error: '当前浏览器无法保存草稿，请先完成提交。',
                }[this.applicationDraftState] || '填写内容会自动保存到本机，提交成功或重置后清除。';
            },
        },
        created() {
            const account = studentAccount();
            if (!account) return;
            this._applicationDraftAccount = account;
            this._applicationDraftKey = PREFIX + encodeURIComponent(account) + ':' + name;
            const scalar = value => typeof value === 'string' || (typeof value === 'number' && Number.isFinite(value));
            try {
                const raw = localStorage.getItem(this._applicationDraftKey);
                this._applicationDraftLastSaved = raw;
                const draft = raw ? JSON.parse(raw) : null;
                if (draft?.version === 1 && draft.values && typeof draft.values === 'object') {
                    fields.forEach(key => { if (scalar(draft.values[key])) this.form[key] = draft.values[key]; });
                    extras.forEach(key => { if (scalar(draft.extras?.[key])) this[key] = draft.extras[key]; });
                    this.applicationDraftState = 'restored';
                }
            } catch (error) {
                // A corrupt or unavailable cache must never prevent opening the form.
                if (error instanceof SyntaxError) {
                    try { localStorage.removeItem(this._applicationDraftKey); } catch (storageError) { this.applicationDraftState = 'error'; }
                } else this.applicationDraftState = 'error';
            }
            this._stopApplicationDraftWatch = this.$watch(
                () => ({values: Object.fromEntries(fields.map(key => [key, this.form[key]])),
                    extras: Object.fromEntries(extras.map(key => [key, this[key]]))}),
                draft => {
                    if (studentAccount() !== account) return;
                    try {
                        if (!fields.some(key => String(draft.values[key] ?? '').trim())) {
                            this.clearApplicationDraft();
                            return;
                        }
                        const serialized = JSON.stringify({version: 1, ...draft});
                        localStorage.setItem(this._applicationDraftKey, serialized);
                        this._applicationDraftLastSaved = serialized;
                        this.applicationDraftState = 'saved';
                    } catch (error) { this.applicationDraftState = 'error'; }
                },
                // Synchronous writes retain the last keystroke even on an immediate refresh.
                {deep: true, flush: 'sync'},
            );
        },
        beforeUnmount() {
            this._stopApplicationDraftWatch?.();
            this.applicationDraftDisposed = true;
        },
        methods: {
            clearApplicationDraft() {
                if (!this._applicationDraftKey || studentAccount() !== this._applicationDraftAccount) return;
                try {
                    // A late submission response must not erase newer edits made after returning.
                    if (this.applicationDraftDisposed && localStorage.getItem(this._applicationDraftKey) !== this._applicationDraftLastSaved) return;
                    localStorage.removeItem(this._applicationDraftKey);
                    this._applicationDraftLastSaved = null;
                    this.applicationDraftState = '';
                } catch (error) { this.applicationDraftState = 'error'; }
            },
        },
    };
}
