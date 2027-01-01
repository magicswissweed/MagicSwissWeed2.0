import {User} from 'firebase/auth';
import {Configuration} from '../../gen/msw-api-ts';
import 'firebase/compat/auth';
import 'firebase/compat/firestore';

export async function authConfiguration(token: string | null): Promise<Configuration> {
    let config: Configuration;
    if (token) {
        config = new Configuration({
            baseOptions: {
                headers: {Authorization: 'Bearer ' + token},
            },
        });
    } else {
        config = new Configuration({});
    }

    return config;
}

export async function getFreshToken(user: User | null): Promise<string | null> {
    return user ? user.getIdToken() : null;
}

export async function freshAuthConfiguration(user: User | null): Promise<Configuration> {
    return authConfiguration(await getFreshToken(user));
}
