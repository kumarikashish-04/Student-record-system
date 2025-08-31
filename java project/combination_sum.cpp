#include <bits/stdc++.h>
using namespace std;

// Backtracking function to find combinations that sum to 'k'
void combination(set<vector<int>>&s,vector<int> &arr, int i, int k, vector<int> &sub, int current_sum) {
    if (current_sum == k) {
        s.insert(sub);
        return ;
    }
    if (i >= arr.size() || current_sum > k) return;

    // Include current element
    sub.push_back(arr[i]);
    combination(s,arr, i+1, k, sub, current_sum + arr[i]); // with n repetettion of any element
    // combination(arr, i+1, k, sub, current_sum + arr[i]); // without repetetion of any element
    // Backtrack and exclude current element
    sub.pop_back();
    combination(s,arr, i + 1, k, sub, current_sum);
}

int main() {
    int n;
    cin >> n;
    set<vector<int>>s;
    vector<int> arr(n);
    for (int i = 0; i < n; i++) cin >> arr[i];
    sort(arr.begin(),arr.end());
    int k;
    cout << "target: ";
    cin >> k;

    vector<int> sub;
    combination(s,arr, 0, k, sub, 0);  // start from index 0 and sum 0
    
    for (auto v : s) {
        for (int x : v)
            cout << x << " ";
        cout << endl;
    }
    return 0;
}
