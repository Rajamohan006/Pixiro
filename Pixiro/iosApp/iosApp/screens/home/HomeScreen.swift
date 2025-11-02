//
//  HomeScreen.swift
//  iosApp
//
//  Created by katuri on 6/22/25.
//  Copyright © 2025 orgName. All rights reserved.
//

import SwiftUI

import SwiftUI

struct HomeScreen: View {
    var body: some View {
        NavigationView {
            VStack {
                NavigationLink(destination: ToolScreen()) {
                    VStack {
                        Image(systemName: "plus.circle.fill")
                            .resizable()
                            .frame(width: 100, height: 100)
                            .foregroundColor(Color("colorSecondary"))

                        Text("Go to Tool")
                            .font(.headline)
                            .foregroundColor(.white)
                    }
                }
            }
            .navigationBarTitle("Pixiro", displayMode: .inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Text("Pixiro")
                        .font(.system(size: 30, weight: .bold))
                        .multilineTextAlignment(.leading)
                        .foregroundColor(Color("colorPrimary"))
                        .frame(.)
                }
            }
        }
        .navigationViewStyle(StackNavigationViewStyle())
    }
}

struct HomeScreen_Previews: PreviewProvider {
    static var previews: some View {
        HomeScreen()
    }
}
