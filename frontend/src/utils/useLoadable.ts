import {DependencyList, useCallback, useEffect, useState} from "react";

type Loadable<T> =
    | { status: 'loading' | 'failed', data?: undefined }
    | { status: 'loaded', data: T };

export function useLoadable<T>(load: () => Promise<T>, dependencies: DependencyList) {
    const [loadable, setLoadable] = useState<Loadable<T>>({status: 'loading'});
    const [attempt, setAttempt] = useState(1);

    useEffect(() => {
        let cancelled = false;
        setLoadable({status: 'loading'});
        load()
            .then((data) => {
                if (!cancelled) setLoadable({status: 'loaded', data});
            })
            .catch(() => {
                if (!cancelled) setLoadable({status: 'failed'});
            });
        return () => {
            cancelled = true;
        };
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [...dependencies, attempt]);

    const retry = useCallback(() => setAttempt((previous) => previous + 1), []);

    return {...loadable, retry};
}
