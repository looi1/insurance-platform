import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';

describe('authInterceptor', () => {
  let backend: HttpTestingController;

  beforeEach(() => {
    sessionStorage.setItem(
      'session',
      JSON.stringify({
        token: 'abc',
        expiresAt: '',
        fullName: 'Alice',
        staff: false,
        manager: false,
      }),
    );
    TestBed.configureTestingModule({
      providers: [
        provideRouter([{ path: 'login', children: [] }]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    backend = TestBed.inject(HttpTestingController);
  });

  afterEach(() => sessionStorage.clear());

  it('adds the token to requests', () => {
    TestBed.inject(HttpClient).get('/api/claims').subscribe();

    const request = backend.expectOne('/api/claims').request;
    expect(request.headers.get('Authorization')).toBe('Bearer abc');
  });

  it('logs out when the token is no longer accepted', () => {
    TestBed.inject(HttpClient)
      .get('/api/claims')
      .subscribe({ error: () => undefined });
    backend.expectOne('/api/claims').flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(TestBed.inject(AuthService).session()).toBeNull();
  });
});
